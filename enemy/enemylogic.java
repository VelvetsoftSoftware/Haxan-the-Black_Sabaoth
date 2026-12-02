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
		
    }
}