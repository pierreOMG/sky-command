package com.skycommand;

import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Petit planificateur : exécute une action après N ticks serveur. */
public final class Scheduler {
	private static final class Task {
		int remaining;
		final Runnable action;

		Task(int remaining, Runnable action) {
			this.remaining = remaining;
			this.action = action;
		}
	}

	private static final List<Task> TASKS = new ArrayList<>();
	private static final List<Task> PENDING = new ArrayList<>();

	private Scheduler() {}

	public static void schedule(int delayTicks, Runnable action) {
		PENDING.add(new Task(delayTicks, action));
	}

	public static void tick(MinecraftServer server) {
		TASKS.addAll(PENDING);
		PENDING.clear();
		Iterator<Task> it = TASKS.iterator();
		while (it.hasNext()) {
			Task t = it.next();
			if (--t.remaining <= 0) {
				it.remove();
				t.action.run();
			}
		}
	}

	public static void clear() {
		TASKS.clear();
		PENDING.clear();
	}
}
