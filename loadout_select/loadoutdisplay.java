public class loadoutdisplay {
	private static final int WIDTH = 320;
	private static final int TILESIZE = 16;
	private static final int CATEGORY = 0, INVENTORY = 1, PLAY = 2;
	private static boolean musicrunning = false;

	private static loadoutdata.wand[] unlocked = loadoutdata.getUnlockedWands();
	private static int count = unlocked.length;

	public static int LocationIndicatorWands = 0;

	private static int x = INVENTORY, y = 0;
	private static int animationX = 0;
	private static boolean changing = false;
	private static boolean palettesInitialized = false;
	private static boolean startingFadeOut = false;

	private static byte[][] changed;
	private static byte[][] changedselector;

	private static final byte[][] CATEGORYNAMES = {
		{22, 26, 39, 29, 44},             // Wands
		{15, 26, 28, 45, 44},             // Pacts
		{3, 26, 32, 32, 30, 43, 44},      // Daggers
		{2, 33, 26, 37, 34, 28, 30, 44}   // Chalices
	};

	// PALETTE HANDLING

	private static byte[][] changepalletlocal(byte[][] texture, int offset) {
		byte[][] result = new byte[texture.length][];

		for(int i = 0; i < texture.length; i++) {
			result[i] = new byte[texture[i].length];

			for(int j = 0; j < texture[i].length; j++) {
				int value = texture[i][j] & 0xFF;
				int high = (value >> 4) & 0x0F;
				int low = value & 0x0F;

				if(high != 0)
					high = (high + offset) & 0x0F;

				if(low != 0)
					low = (low + offset) & 0x0F;

				result[i][j] = (byte)((high << 4) | low);
			}
		}
		return result;
	}

	private static void setLoadoutPalettes() {
		spriteLoader.setPalette(0, loadouttextures.LAYER0FRILL);
		spriteLoader.setPalette(1, systemTextures.CHARCOLOR);
		spriteLoader.setPalette(3, loadouttextures.EQUIPMENTEQUIPED);
		spriteLoader.setPalette(4, loadouttextures.EQUIPMENTSELECTED);
		
		changed = changepalletlocal(loadouttextures.SELECTITEMFRAME, 8);
		changedselector = changepalletlocal(loadouttextures.CATEGORY_SELECTER, 8);

		palettesInitialized = true;
	}

	// DRAWING HELPERS

	private static int centertext(byte[] text) {
		return Math.max(0, (WIDTH - text.length * TILESIZE) / 2);
	}

	private static void drawcenteredtext(Window window, byte[] text, int y, int bottom) {
		utility.drawText(text, window, centertext(text), y, WIDTH, bottom);
	}

	private static loadoutdata.wand getcurrentwand() {
		if(count == 0)
			return null;

		return unlocked[LocationIndicatorWands];
	}

	public static int getLayer(int section) {
		return section == x ? 4 : 0;
	}

	// INTERFACE DRAWING

	private static void drawfrill(Window window) {
		for(int i = 0; i < 9; i++) {
			spriteLoader.drawtexture(window, 0, loadouttextures.ABOVEEQUIPMENTTYPE, i, 88 + i * TILESIZE, 0, 100);
		}

		int layer = getLayer(INVENTORY);

		byte[][] texture = layer == 4 ? loadouttextures.SELECTITEMFRAME : changed;

		for(int i = 0; i < 9; i++) {
			spriteLoader.drawtexture(window, layer, texture, i, 136 + (i % 3) * TILESIZE, 80 + (i / 3) * TILESIZE, 100);
		}
	}

	private static void drawequipmentbox(Window window) {
		spriteLoader.drawtexture(window, 3, loadouttextures.EQUPMENTSECTEDICON, 0, 64, 48, 100);
	}

	private static void drawcategory(Window window) {
		byte[] name = CATEGORYNAMES[y];

		int startX = centertext(name);
		int leftX = startX - TILESIZE;
		int rightX = startX + name.length * TILESIZE;
		int layer = getLayer(CATEGORY);

		byte[][] texture = layer == 4 ? loadouttextures.CATEGORY_SELECTER : changedselector;

		drawcenteredtext(window, name, 24, 42);

		for(int i = 0; i < 2; i++) {
			int posY = 16 + i * TILESIZE;

			spriteLoader.drawtexture(window, layer, texture, i * 2, leftX, posY, 100);
			spriteLoader.drawtexture(window, layer, texture, i * 2 + 1, rightX, posY, 100);
		}
	}

	private static void drawiteminfo(Window window) {
		loadoutdata.wand selected = getcurrentwand();

		if(selected == null)
			return;

		drawcenteredtext(window, selected.NAME, 152, 170);
		utility.drawText(selected.DESCRIPTION, window, 16, 180, 304, 234);
	}
	
	private static void drawplay(Window window) {
		int layer = getLayer(PLAY);

		for(int i = 0; i < 2; i++) {
			spriteLoader.drawtexture(window, layer, loadouttextures.PLAYBUTTON, i, 280 + (i * TILESIZE), 128, 100);
		}
	}

	// INPUT HANDLING

	public static void listener() {
		x = utility.singlebuttonupdown(x, PLAY);

		switch(x) {
			case CATEGORY:
				y = utility.singlebuttonleftright(
					y, CATEGORYNAMES.length - 1);
				break;

			case INVENTORY:
				carousellistener();
				break;

			case PLAY:
				if(utility.enter())
					startingFadeOut = true;
				break;
		}
	}

	private static void carousellistener() {
		if(changing || count == 0)
			return;

		int oldlocation = LocationIndicatorWands;

		LocationIndicatorWands = utility.singlebuttonleftright(
			LocationIndicatorWands, count - 1);

		if(oldlocation != LocationIndicatorWands) {
			animationX = oldlocation > LocationIndicatorWands
				? -TILESIZE : TILESIZE;

			changing = true;
		}
	}

	// CAROUSEL HANDLING

	private static void updatecarousel() {
		if(!changing)
			return;

		animationX -= Integer.signum(animationX);

		if(animationX == 0)
			changing = false;
	}

	private static void drawcarousel(Window window, int buffer,
									 byte[][] texture, int textureid) {
		if(texture == null || count == 0)
			return;

		for(int i = 0; i < count; i++) {
			int posX = 152 + getPosition(i) * TILESIZE + animationX;

			spriteLoader.drawtexture(window, buffer,
				texture, textureid, posX, 96, 100);
		}
	}

	public static int getPosition(int i) {
		if(count == 0)
			return 0;

		int position = Math.floorMod(
			i - LocationIndicatorWands, count);

		return CalculateCarouselPosition(position);
	}

	private static int CalculateCarouselPosition(int currentIndex) {
		return currentIndex % 2 == 0
			? currentIndex / 2
			: -(currentIndex / 2) - 1;
	}

	// GETTERS

	public static int getSelectedCategory() {
		return y;
	}

	public static int getSelectedWand() {
		return LocationIndicatorWands;
	}

	// MAIN DISPLAY

	public static void inventorydraw(Window window) {
		if(!palettesInitialized)
			setLoadoutPalettes();
		
		if (!musicrunning) {
			main.music.playMidi(11);
			musicrunning = true;
		}
		

		if(!startingFadeOut)
			listener();

		updatecarousel();

		drawfrill(window);
		drawequipmentbox(window);
		drawcategory(window);
		drawplay(window);
		drawiteminfo(window);

		// Draw carousel when equipment textures are available.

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
	}
	
	public static void reset() {
		palettesInitialized = false;
		startingFadeOut = false;
		musicrunning = false;
	}
}