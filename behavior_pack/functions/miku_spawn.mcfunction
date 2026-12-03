# Spawn one Miku beside each player the first time the tick function sees them.
execute as @a[tag=!miku_spawned] at @s run summon miku:companion ~1.5 ~ ~
tag @a[tag=!miku_spawned] add miku_spawned
