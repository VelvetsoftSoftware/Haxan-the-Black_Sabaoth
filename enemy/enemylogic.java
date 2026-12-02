public class enemylogic {
    public static final int SCREEN_WIDTH = 320;

    public static void spawnenemies() {
		//(byte spawnerpattern, byte amount, byte enemytype, short spawnX, short spawnY, int timer, int spacing) 
        // First wave
        enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)80, 0, 32);
		enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)100, 15, 32);
		enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)60, 30, 32);
        // Second wave
		enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)30, 290, 32);
		enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)70, 275, 32);
		enemyspawner.spawner((byte)0, (byte)7, (byte)0,(short)320, (short)150, 305, 32);
		///third
        enemyspawner.spawner((byte)1, (byte)20, (byte)0,(short)320, (short)120, 540, 32);
        enemyspawner.spawner((byte)2, (byte)20, (byte)0,(short)320, (short)120, 540, 32);
        // Fourth wave
        enemyspawner.spawner((byte)0, (byte)10, (byte)1,(short)320, (short)60, 1230, 48);
		enemyspawner.spawner((byte)0, (byte)10, (byte)1,(short)320, (short)150, 1230, 48);
		enemyspawner.spawner((byte)1, (byte)20, (byte)0,(short)320, (short)120, 1260, 32);
        enemyspawner.spawner((byte)2, (byte)20, (byte)0,(short)320, (short)120, 1260, 32);
				// Fifth wave - staggered staircase
		enemyspawner.spawner((byte)0, (byte)5, (byte)0, (short)320, (short)30, 2100, 40);
		enemyspawner.spawner((byte)0, (byte)5, (byte)0, (short)320, (short)70, 2140, 40);
		enemyspawner.spawner((byte)0, (byte)5, (byte)0, (short)320, (short)110, 2180, 40);
		enemyspawner.spawner((byte)0, (byte)5, (byte)0, (short)320, (short)150, 2220, 40);

		// Sixth wave - alternating serpents
		enemyspawner.spawner((byte)1, (byte)12, (byte)0, (short)320, (short)100, 2700, 48);
		enemyspawner.spawner((byte)2, (byte)12, (byte)0, (short)320, (short)140, 3000, 48);

		// Seventh wave - narrow passage
		enemyspawner.spawner((byte)0, (byte)12, (byte)1, (short)320, (short)40, 3900, 64);
		enemyspawner.spawner((byte)0, (byte)12, (byte)1, (short)320, (short)180, 3900, 64);
		enemyspawner.spawner((byte)1, (byte)8, (byte)0, (short)320, (short)120, 4100, 64);

		// Eighth wave - descending formation
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)30, 5100, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)60, 5160, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)90, 5220, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)120, 5280, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)150, 5340, 32);

		// Ninth wave - ascending formation
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)180, 5700, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)150, 5760, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)120, 5820, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)90, 5880, 32);
		enemyspawner.spawner((byte)0, (byte)4, (byte)0, (short)320, (short)60, 5940, 32);

		// Tenth wave - intertwined serpents
		enemyspawner.spawner((byte)1, (byte)20, (byte)0, (short)320, (short)120, 6600, 48);
		enemyspawner.spawner((byte)2, (byte)20, (byte)0, (short)320, (short)120, 6624, 48);

		// Eleventh wave - heavy escorts
		enemyspawner.spawner((byte)0, (byte)8, (byte)1, (short)320, (short)110, 8100, 96);
		enemyspawner.spawner((byte)0, (byte)8, (byte)0, (short)320, (short)80, 8116, 96);
		enemyspawner.spawner((byte)0, (byte)8, (byte)0, (short)320, (short)140, 8116, 96);

		// Twelfth wave - alternating walls
		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)30, 9300, 48);
		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)60, 9300, 48);

		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)150, 9660, 48);
		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)180, 9660, 48);

		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)30, 10020, 48);
		enemyspawner.spawner((byte)0, (byte)6, (byte)0, (short)320, (short)60, 10020, 48);

		// Thirteenth wave - forest swarm
		enemyspawner.spawner((byte)1, (byte)20, (byte)0, (short)320, (short)90, 10800, 40);
		enemyspawner.spawner((byte)2, (byte)20, (byte)0, (short)320, (short)150, 10820, 40);
		enemyspawner.spawner((byte)0, (byte)8, (byte)1, (short)320, (short)120, 11000, 96);

		// Fourteenth wave - closing passage
		enemyspawner.spawner((byte)0, (byte)8, (byte)0, (short)320, (short)20, 12000, 64);
		enemyspawner.spawner((byte)0, (byte)8, (byte)0, (short)320, (short)200, 12000, 64);
		enemyspawner.spawner((byte)0, (byte)8, (byte)1, (short)320, (short)60, 12200, 64);
		enemyspawner.spawner((byte)0, (byte)8, (byte)1, (short)320, (short)160, 12200, 64);

		// Fifteenth wave - relentless serpents
		enemyspawner.spawner((byte)1, (byte)25, (byte)0, (short)320, (short)120, 13200, 40);
		enemyspawner.spawner((byte)2, (byte)25, (byte)0, (short)320, (short)120, 13220, 40);

		// Sixteenth wave - heavy assault
		enemyspawner.spawner((byte)0, (byte)12, (byte)1, (short)320, (short)40, 14500, 64);
		enemyspawner.spawner((byte)0, (byte)12, (byte)1, (short)320, (short)180, 14500, 64);
		enemyspawner.spawner((byte)1, (byte)12, (byte)0, (short)320, (short)120, 14600, 48);
		enemyspawner.spawner((byte)2, (byte)12, (byte)0, (short)320, (short)120, 14624, 48);

		// Seventeenth wave - final swarm
		enemyspawner.spawner((byte)1, (byte)30, (byte)0, (short)320, (short)100, 15600, 32);
		enemyspawner.spawner((byte)2, (byte)30, (byte)0, (short)320, (short)140, 15616, 32);
		enemyspawner.spawner((byte)0, (byte)10, (byte)1, (short)320, (short)30, 15800, 96);
		enemyspawner.spawner((byte)0, (byte)10, (byte)1, (short)320, (short)190, 15800, 96);

		// Eighteenth wave - final resistance
		enemyspawner.spawner((byte)0, (byte)10, (byte)1, (short)320, (short)60, 17100, 48);
		enemyspawner.spawner((byte)0, (byte)10, (byte)1, (short)320, (short)160, 17100, 48);
		enemyspawner.spawner((byte)1, (byte)10, (byte)0, (short)320, (short)120, 17124, 48);
		enemyspawner.spawner((byte)2, (byte)10, (byte)0, (short)320, (short)120, 17148, 48);

		// End of level / boss encounter at 18000
    }
}