package net.goldtreeservers.worldguardextraflags.respawn;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DeathLocationCache<T>
{
	private final Map<UUID, T> deathLocations = new ConcurrentHashMap<>();

	public void record(UUID playerId, T location)
	{
		this.deathLocations.put(playerId, location);
	}

	public T consumeOrDefault(UUID playerId, T fallback)
	{
		T deathLocation = this.deathLocations.remove(playerId);
		return deathLocation != null ? deathLocation : fallback;
	}

	public void clear(UUID playerId)
	{
		this.deathLocations.remove(playerId);
	}
}
