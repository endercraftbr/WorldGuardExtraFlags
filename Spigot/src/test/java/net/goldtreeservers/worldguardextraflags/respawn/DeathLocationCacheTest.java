package net.goldtreeservers.worldguardextraflags.respawn;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class DeathLocationCacheTest
{
	private DeathLocationCache<String> cache;

	@BeforeEach
	void setUp()
	{
		this.cache = new DeathLocationCache<>();
	}

	@Test
	void consumeOrDefault_usesRecordedDeathLocationInsteadOfFallback()
	{
		UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

		this.cache.record(playerId, "arena-death");

		assertEquals("arena-death", this.cache.consumeOrDefault(playerId, "server-spawn"));
	}

	@Test
	void consumeOrDefault_usesFallbackWhenNoDeathWasRecorded()
	{
		UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

		assertEquals("server-spawn", this.cache.consumeOrDefault(playerId, "server-spawn"));
	}

	@Test
	void consumeOrDefault_forgetsDeathLocationAfterFirstConsume()
	{
		UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000003");

		this.cache.record(playerId, "arena-death");
		this.cache.consumeOrDefault(playerId, "server-spawn");

		assertEquals("server-spawn", this.cache.consumeOrDefault(playerId, "server-spawn"));
	}

	@Test
	void record_keepsLatestDeathLocation()
	{
		UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000004");

		this.cache.record(playerId, "first-death");
		this.cache.record(playerId, "second-death");

		assertEquals("second-death", this.cache.consumeOrDefault(playerId, "server-spawn"));
	}

	@Test
	void clear_makesSubsequentResolveUseFallback()
	{
		UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000005");

		this.cache.record(playerId, "arena-death");
		this.cache.clear(playerId);

		assertEquals("server-spawn", this.cache.consumeOrDefault(playerId, "server-spawn"));
	}

	@Test
	void record_doesNotLeakAcrossPlayers()
	{
		UUID deadPlayer = UUID.fromString("00000000-0000-0000-0000-000000000006");
		UUID otherPlayer = UUID.fromString("00000000-0000-0000-0000-000000000007");

		this.cache.record(deadPlayer, "arena-death");

		assertEquals("other-spawn", this.cache.consumeOrDefault(otherPlayer, "other-spawn"));
		assertSame("arena-death", this.cache.consumeOrDefault(deadPlayer, "server-spawn"));
	}
}
