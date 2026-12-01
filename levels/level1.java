public class level1 {
	//get spawn logic outta here and get ending screen outta here
	private static final int TILE_SIZE = 16;
	private static final int SCREEN_WIDTH = 320;
	private static final int SCREEN_HEIGHT = 240;

	private static final int SPAWN_DELAY = 90;
	private static final int SPAWN_MIN_Y = 32;
	private static final int SPAWN_RANGE_Y = 110;

	private static int xscroll = 0;
	private static int xpos0 = 0, xpos1 = 0, xpos2 = 0, xpos3 = 0;
	private static int cutsceneStage = 0;
	private static int bobCounter = 0, bobOffset = 0;
	private static int spawnCounter = 0;

	private static boolean startingFadeOut = false;
	private static boolean palettesInitialized = false;
	private static boolean introcutscene = false;
	private static boolean musicrunning = false;
	private static boolean dead = false;

	public static final int[][] Background_BUFFER_1 = new int[15][20];

	private static final byte[] YOUDEAD = {
		24, 40, 46, 72, 3, 30, 26, 29
	};

	static {
		playermove.xplayer = -32;
		playermove.yplayer = 240;

		int tx = 0;

		for(int y = 0; y < 15; y++) {
			for(int x = 0; x < 20; x++) {
				Background_BUFFER_1[y][x] = tx++;
			}
		}
	}

	// INITIALIZATION

	private static void initializePalettes() {
		spriteLoader.setPalette(0, level1textures.PALETTELEVEL1TEXTURES);
		spriteLoader.setPalette(1, level1textures.MOONPALETTE);
		spriteLoader.setPalette(2, level1textures.TREEPALETTE);
		spriteLoader.setPalette(3, player.PLAYERPALETTE);
		spriteLoader.setPalette(4, level1textures.TREEPALETTE);

		palettesInitialized = true;
	}

	private static void initializemusic() {
		if(musicrunning)
			return;

		main.music.playMidi(10);
		musicrunning = true;
	}

	// ENEMY HANDLING

	private static void spawnenemies() {
		spawnCounter++;

		if(spawnCounter < SPAWN_DELAY)
			return;

		spawnCounter = 0;

		short spawnX = SCREEN_WIDTH;
		short spawnY = (short)(SPAWN_MIN_Y +
			((mathlib.byteRNG() * SPAWN_RANGE_Y) >> 8));

		enemyspawner.spawner((byte)0, (byte)0, (byte)0, spawnX, spawnY, 0);
	}

	// GAMEPLAY

	private static void gameplay(Window window) {
		int[] position = playermove.listener(
			playermove.xplayer,
			playermove.yplayer
		);

		playermove.xplayer = position[0];
		playermove.yplayer = position[1];
		playermove.checkbounds();
		spawnenemies();
		spawnenemies();
		enemyspawner.straightline();
		enemyspawner.updatecollision(window);
		utility.bulletcall(window, (byte)3);
		bulletdata.drawbullets(window, (byte)3);

		if(enemyspawner.playerhit(
			playermove.xplayer,
			playermove.yplayer + bobOffset)) {

			dead = true;
			spriteLoader.setPalette(1, systemTextures.CHARCOLOR);
			return;
		}
		enemyspawner.drawenemies(window, (byte)3);

		updateparallax();
	}

	private static void updateparallax() {
		if(xscroll % 500 == 0)
			xpos0++;

		if(xscroll % 45 == 0 && xpos1 < 192)
			xpos1++;

		xpos2 += 2;
		xpos3++;
	}

	// INTRO CUTSCENE

	private static void cutscene() {
		switch(cutsceneStage) {
			case 0:
				if(xscroll % 2 == 0) {
					playermove.xplayer += 3;

					if(playermove.yplayer > 70)
						playermove.yplayer -= 2;
				}

				if(playermove.xplayer >= 220) {
					playermove.xplayer = 220;
					cutsceneStage = 1;
				}

				xpos2 += 4;
				xpos3 += 3;
				break;

			case 1:
				if(xscroll % 2 == 0)
					playermove.xplayer -= 2;

				if(playermove.xplayer <= 20) {
					playermove.xplayer = 20;
					cutsceneStage = 2;
				}

				xpos2 += 3;
				xpos3 += 2;
				break;

			case 2:
				if(playermove.yplayer > 70)
					playermove.yplayer--;
				else if(playermove.yplayer < 70)
					playermove.yplayer++;
				else
					introcutscene = true;

				xpos2 += 3;
				xpos3 += 2;
				break;
		}
	}

	private static void updatebob() {
		bobCounter++;

		switch((bobCounter / 12) % 4) {
			case 0:
				bobOffset = 0;
				break;

			case 1:
			case 3:
				bobOffset = -1;
				break;

			case 2:
				bobOffset = -2;
				break;
		}
	}

	// DEATH SCREEN

	private static void YOUDEAD(Window window) {
		window.clearBuffers();

		java.util.Arrays.fill(window.getBuffer(0), 0xFF000000);
		utility.drawText(YOUDEAD, window, 96, 112, 320, 132);

		window.compose();
		window.repaint();
	}

	// LEVEL RENDERING

	private static void drawlevel(Window window) {
		drawBackground(window, 0, level1textures.BACKGROUNDARABORA, 22, 15, xpos0, 0);
		utility.drawImage(window, level1textures.MOONTEXTURE, 8, 192 - xpos1, 36, 100, 1);
		drawBackground(window, 4, level1textures.TREES1TEXTURE, 45, 15, xpos2, 0);
		drawBackground(window, 2, level1textures.TREES2TEXTURE, 45, 15, xpos3, 0);
		utility.drawImage(window, player.PLAYERSPRITE, 2, playermove.xplayer, playermove.yplayer + bobOffset, 100, 3);
	}

	private static void drawBackground(Window window, int layer, byte[][] texture, int imageWidth, int imageHeight, int scrollX, int scrollY) {

		int backgroundWidth = imageWidth * TILE_SIZE;
		int backgroundHeight = imageHeight * TILE_SIZE;
		int wrappedX = Math.floorMod(scrollX, backgroundWidth);
		int wrappedY = Math.floorMod(scrollY, backgroundHeight);
		int firstTileX = wrappedX / TILE_SIZE;
		int firstTileY = wrappedY / TILE_SIZE;
		int offsetX = wrappedX % TILE_SIZE;
		int offsetY = wrappedY % TILE_SIZE;
		int columns = (SCREEN_WIDTH + offsetX + TILE_SIZE - 1) / TILE_SIZE;
		int rows = (SCREEN_HEIGHT + offsetY + TILE_SIZE - 1) / TILE_SIZE;

		for(int y = 0; y < rows; y++) {
			int tileY = (firstTileY + y) % imageHeight;
			for(int x = 0; x < columns; x++) {
				int tileX = (firstTileX + x) % imageWidth;
				int tile = tileY * imageWidth + tileX;
				spriteLoader.drawtexture(window, layer, texture, tile, x * TILE_SIZE - offsetX, y * TILE_SIZE - offsetY, 100);
			}
		}
	}

	// MAIN LEVEL LOOP

	public static void drawmainmenu(Window window) {

		if(!palettesInitialized)
			initializePalettes();

		initializemusic();
		updatebob();

		if(introcutscene)
			gameplay(window);
		else
			cutscene();

		if(dead) {
			main.music.sendText("You Dead");
			YOUDEAD(window);
			return;
		}

		drawlevel(window);
		window.compose();

		if(startingFadeOut) {
			window.fadeOUT(window);
		}
		else if(main.firstrun != 1) {
			window.fadeIN(window);
		}
		else {
			window.repaint();
		}

		xscroll++;
	}
}