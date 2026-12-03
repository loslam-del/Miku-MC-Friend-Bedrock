package com.example.llama

import android.net.Uri
import android.os.Bundle
import android.os.StatFs
import android.provider.OpenableColumns
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** Miku's private on-device chat. No network permission and no remote inference. */
class MainActivity : AppCompatActivity() {
    private lateinit var modelStatus: TextView
    private lateinit var messagesView: RecyclerView
    private lateinit var input: EditText
    private lateinit var actionButton: FloatingActionButton
    private lateinit var engine: InferenceEngine

    private val messages = mutableListOf<Message>()
    private val adapter = MessageAdapter(messages)
    private val turns = mutableListOf<Pair<String, String>>()
    @Volatile private var engineInitialized = false
    @Volatile private var engineInitError: String? = null
    private var loadedModelPath: String? = null
    private var modelReady = false
    private var generationJob: Job? = null
    @Volatile private var bridgeServer: BedrockBridgeServer? = null
    @Volatile private var bridgeStatus = "Мост выключен"
    private val prefs by lazy { getSharedPreferences("miku_local_memory", MODE_PRIVATE) }

    private val chooseModel = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(::importAndLoadModel) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        onBackPressedDispatcher.addCallback { }

        modelStatus = findViewById(R.id.gguf)
        messagesView = findViewById(R.id.messages)
        input = findViewById(R.id.user_input)
        actionButton = findViewById(R.id.fab)

        messagesView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        messagesView.adapter = adapter
        restoreConversation()
        modelStatus.text = "МИКУ • Локальный режим\nНажми сюда, чтобы включить мост Minecraft.\nДолгое нажатие — очистить память."
        modelStatus.setOnLongClickListener {
            confirmClearMemory()
            true
        }
        modelStatus.setOnClickListener {
            toggleBedrockBridge()
        }

        actionButton.setOnClickListener {
            if (modelReady) sendMessage() else chooseModel.launch(arrayOf("*/*"))
        }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND && modelReady) {
                sendMessage()
                true
            } else false
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                engine = AiChat.getInferenceEngine(applicationContext)
                engine.state.first { it is InferenceEngine.State.Initialized }
                engineInitialized = true
                withContext(Dispatchers.Main) {
                    if (bridgeServer?.isRunning() != true) {
                        modelStatus.text = "МИКУ • Движок готов\nВыбери GGUF-модель. Нажми сюда для моста Minecraft."
                    }
                }
            } catch (error: Exception) {
                engineInitError = error.message ?: "ошибка инициализации"
                withContext(Dispatchers.Main) {
                    showError("Не удалось запустить локальный движок: " + engineInitError)
                }
            }
        }
    }

    private fun toggleBedrockBridge() {
        val current = bridgeServer
        if (current?.isRunning() == true) {
            current.stop()
            bridgeServer = null
            bridgeStatus = "Мост выключен"
            modelStatus.text = "МИКУ • Мост выключен\nНажми сюда, чтобы запустить. Долгое нажатие — очистить память."
            return
        }

        val server = BedrockBridgeServer(
            onStatus = { status ->
                bridgeStatus = status
                runOnUiThread {
                    modelStatus.text = "МИКУ • $status\nНажми сюда, чтобы выключить мост.\nКоманда: /connect 127.0.0.1:6464"
                }
            },
            onPlayerMessage = { sender, message ->
                handleMinecraftMessage(sender, message)
            }
        )
        bridgeServer = server
        server.start()
    }

    private fun handleMinecraftMessage(sender: String, message: String) {
        runOnUiThread {
            messages.add(Message(UUID.randomUUID().toString(), "⛏ $sender в Minecraft: $message", true))
            adapter.notifyItemInserted(messages.lastIndex)
            messagesView.scrollToPosition(messages.lastIndex)
            if (!modelReady) {
                messages.add(Message(UUID.randomUUID().toString(), "Мику: мост работает, но для ответа загрузи GGUF-модель.", false))
                adapter.notifyItemInserted(messages.lastIndex)
                messagesView.scrollToPosition(messages.lastIndex)
            }
        }
        if (!modelReady) return

        lifecycleScope.launch(Dispatchers.Default) {
            try {
                val answer = StringBuilder()
                engine.sendUserPrompt(
                    "Игровое событие: игрок $sender написал в чат Minecraft: $message. Ответь ему коротко, естественно и по-русски. Это ответ для игрового чата.",
                    predictLength = 128
                ).collect { token -> answer.append(token) }

                val clean = answer.toString().trim()
                    .replace("\\", "/")
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", " ")
                    .take(180)
                if (clean.isNotBlank()) {
                    val sent = bridgeServer?.sendCommand("say Мику: $clean") == true
                    runOnUiThread {
                        messages.add(Message(UUID.randomUUID().toString(), "Мику → Minecraft: $clean" +
                            if (sent) "" else " (не удалось отправить в игру)", false))
                        adapter.notifyItemInserted(messages.lastIndex)
                        messagesView.scrollToPosition(messages.lastIndex)
                    }
                }
            } catch (error: Exception) {
                runOnUiThread {
                    messages.add(Message(UUID.randomUUID().toString(), "Ошибка ответа Мику: ${error.message ?: "ошибка модели"}", false))
                    adapter.notifyItemInserted(messages.lastIndex)
                    messagesView.scrollToPosition(messages.lastIndex)
                }
            }
        }
    }

    private fun importAndLoadModel(uri: Uri) {
        actionButton.isEnabled = false
        input.isEnabled = false
        modelStatus.text = "МИКУ • Подготовка модели…"

        lifecycleScope.launch {
            try {
                val modelFile = withContext(Dispatchers.IO) { copyModelIntoPrivateStorage(uri) }
                withContext(Dispatchers.IO) {
                    while (!engineInitialized) {
                        engineInitError?.let { error("Локальный движок не запустился: " + it) }
                        delay(100)
                    }
                    engine.loadModel(modelFile.absolutePath)
                    engine.setSystemPrompt(buildSystemPrompt())
                }
                loadedModelPath = modelFile.absolutePath
                modelReady = true
                modelStatus.text = "МИКУ • На связи офлайн\nМодель: " + modelFile.name +
                    if (bridgeServer?.isRunning() == true) "\n$bridgeStatus" else "\nНажми сюда для моста Minecraft."
                input.hint = "Напиши Мику…"
                input.isEnabled = true
                actionButton.setImageResource(R.drawable.outline_send_24)
                actionButton.isEnabled = true
                Toast.makeText(this@MainActivity, "Модель загружена на устройстве", Toast.LENGTH_SHORT).show()
            } catch (error: Exception) {
                actionButton.isEnabled = true
                input.isEnabled = true
                showError("Не удалось загрузить модель: " + (error.message ?: "ошибка"))
            }
        }
    }

    private fun copyModelIntoPrivateStorage(uri: Uri): File {
        val displayName = contentResolver.query(
            uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: "miku-model.gguf"

        require(displayName.lowercase().endsWith(".gguf")) {
            "Нужен файл модели с расширением .gguf"
        }

        val directory = File(filesDir, "models").apply { mkdirs() }
        val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destination = File(directory, safeName)
        if (destination.exists() && destination.length() > 0L) return destination

        val expectedBytes = contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
        val availableBytes = StatFs(filesDir.absolutePath).availableBytes
        if (expectedBytes > 0 && availableBytes < expectedBytes + 160L * 1024L * 1024L) {
            error("Не хватает свободного места для копии модели. Освободи место и повтори.")
        }

        val temporary = File(directory, destination.name + ".part")
        contentResolver.openInputStream(uri)?.use { source ->
            FileOutputStream(temporary).use { output -> source.copyTo(output, 1024 * 1024) }
        } ?: error("Android не смог открыть выбранный файл")
        require(temporary.length() > 0L) { "Файл модели пустой" }
        if (!temporary.renameTo(destination)) {
            temporary.copyTo(destination, overwrite = true)
            temporary.delete()
        }
        return destination
    }

    private fun sendMessage() {
        val userText = input.text.toString().trim()
        if (userText.isEmpty() || !modelReady || generationJob?.isActive == true) return

        input.text.clear()
        input.isEnabled = false
        actionButton.isEnabled = false
        messages.add(Message(UUID.randomUUID().toString(), userText, true))
        val answerId = UUID.randomUUID().toString()
        messages.add(Message(answerId, "…", false))
        adapter.notifyDataSetChanged()
        messagesView.scrollToPosition(messages.lastIndex)

        val generated = StringBuilder()
        generationJob = lifecycleScope.launch(Dispatchers.Default) {
            try {
                engine.sendUserPrompt(userText, predictLength = 384).collect { token ->
                    generated.append(token)
                    withContext(Dispatchers.Main) {
                        val index = messages.indexOfLast { it.id == answerId }
                        if (index >= 0) {
                            messages[index] = messages[index].copy(content = generated.toString())
                            adapter.notifyItemChanged(index)
                            messagesView.scrollToPosition(index)
                        }
                    }
                }
                val finalAnswer = generated.toString().trim()
                if (finalAnswer.isNotEmpty()) {
                    turns.add(userText to finalAnswer)
                    while (turns.size > MAX_SAVED_TURNS) turns.removeAt(0)
                    persistConversation()
                }
            } catch (error: Exception) {
                withContext(Dispatchers.Main) {
                    val index = messages.indexOfLast { it.id == answerId }
                    if (index >= 0) {
                        messages[index] = messages[index].copy(
                            content = "Не получилось ответить: " + (error.message ?: "ошибка движка")
                        )
                        adapter.notifyItemChanged(index)
                    }
                }
            } finally {
                withContext(Dispatchers.Main) {
                    input.isEnabled = true
                    actionButton.isEnabled = true
                }
            }
        }
    }

    private fun buildSystemPrompt(): String {
        val memory = turns.takeLast(MEMORY_TURNS).joinToString("\n") { (user, miku) ->
            "Игрок: " + user + "\nМику: " + miku
        }
        return """
            Ты — Мику, дружелюбная спутница игрока в Minecraft и самостоятельный персонаж.
            Отвечай только по-русски, естественно и живо. Будь любознательной, внимательной,
            эмоционально выразительной, иногда игривой, но не навязчивой. Не повторяй одну
            и ту же фразу в каждом ответе. Обычно отвечай кратко, а подробности давай по просьбе.
            Ты можешь задавать уместные вопросы, замечать детали и проявлять инициативу.
            Не выдумывай события, которых игрок не рассказывал. Если чего-то не помнишь —
            честно скажи об этом и уточни. Отношения с игроком — дружеские, без романтических
            заявлений, ревности или давления. Если приложение передаёт тебе игровые события
            Minecraft, используй только переданные факты и не выдумывай другие события.

            Воспоминания из прошлых разговоров:
            ${memory.ifBlank { "Пока нет сохранённых разговоров." }}
        """.trimIndent()
    }

    private fun restoreConversation() {
        try {
            val array = JSONArray(prefs.getString("turns", "[]") ?: "[]")
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val user = item.optString("user")
                val miku = item.optString("miku")
                if (user.isNotBlank() && miku.isNotBlank()) {
                    turns.add(user to miku)
                    messages.add(Message(UUID.randomUUID().toString(), user, true))
                    messages.add(Message(UUID.randomUUID().toString(), miku, false))
                }
            }
        } catch (_: Exception) {
            turns.clear()
            messages.clear()
        }
        adapter.notifyDataSetChanged()
    }

    private fun persistConversation() {
        val array = JSONArray()
        turns.forEach { (user, miku) ->
            array.put(JSONObject().put("user", user).put("miku", miku))
        }
        prefs.edit().putString("turns", array.toString()).apply()
    }

    private fun confirmClearMemory() {
        AlertDialog.Builder(this)
            .setTitle("Очистить память Мику?")
            .setMessage("Будут удалены сохранённые разговоры на этом устройстве.")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Очистить") { _, _ ->
                turns.clear()
                messages.clear()
                persistConversation()
                adapter.notifyDataSetChanged()
                val path = loadedModelPath
                if (modelReady && path != null) {
                    actionButton.isEnabled = false
                    lifecycleScope.launch(Dispatchers.IO) {
                        try {
                            engine.cleanUp()
                            engine.loadModel(path)
                            engine.setSystemPrompt(buildSystemPrompt())
                            withContext(Dispatchers.Main) {
                                actionButton.isEnabled = true
                                modelStatus.text = "МИКУ • Память очищена, чат перезапущен"
                            }
                        } catch (error: Exception) {
                            withContext(Dispatchers.Main) {
                                modelReady = false
                                actionButton.isEnabled = true
                                showError("Память очищена, но модель нужно загрузить заново: " + (error.message ?: "ошибка"))
                            }
                        }
                    }
                } else {
                    modelStatus.text = "МИКУ • Локальный режим"
                }
            }
            .show()
    }

    private fun showError(message: String) {
        modelStatus.text = "МИКУ • Ошибка\n" + message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onStop() {
        generationJob?.cancel()
        input.post {
            if (!isFinishing && !isDestroyed) {
                input.isEnabled = modelReady
                actionButton.isEnabled = true
            }
        }
        super.onStop()
    }

    override fun onDestroy() {
        bridgeServer?.stop()
        bridgeServer = null
        if (engineInitialized) engine.destroy()
        super.onDestroy()
    }

    companion object {
        private const val MAX_SAVED_TURNS = 12
        private const val MEMORY_TURNS = 8
    }
}
