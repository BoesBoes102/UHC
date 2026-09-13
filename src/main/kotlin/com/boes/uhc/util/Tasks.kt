package com.boes.uhc.util

import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask

class Tasks(private val plugin: Plugin) {

    private val active = mutableSetOf<BukkitTask>()

    fun later(delayTicks: Long, block: () -> Unit): BukkitTask = track(
        object : BukkitRunnable() {
            override fun run() {
                untrack(this.taskId)
                block()
            }
        }.runTaskLater(plugin, delayTicks)
    )

    fun timer(delayTicks: Long, periodTicks: Long, block: () -> Unit): BukkitTask = track(
        object : BukkitRunnable() {
            override fun run() = block()
        }.runTaskTimer(plugin, delayTicks, periodTicks)
    )

    fun everySecond(block: () -> Unit): BukkitTask = timer(20L, 20L, block)

    fun cancel(task: BukkitTask?) {
        if (task == null) return
        task.cancel()
        active.remove(task)
    }

    fun cancelAll() {
        active.forEach { it.cancel() }
        active.clear()
    }

    private fun track(task: BukkitTask): BukkitTask {
        active.add(task)
        return task
    }

    private fun untrack(taskId: Int) {
        active.removeIf { it.taskId == taskId }
    }
}
