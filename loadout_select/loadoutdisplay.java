public class loadoutdisplay {
	private static loadoutdata.wand[] unlocked = loadoutdata.getUnlockedWands();
	private static int count = unlocked.length;
	public static int LocationIndicatorWands = 0;
	private static int x = 1, y = 0;
	private static int animationX = 0;
	private static int oldlocation = 0, direction = 0;
	private static int selectedWand = 0;
	private static boolean changing = false;
	private static boolean palettesSet = false;
	private static boolean startingFadeOut = false;
	private static byte[][] changed;
	private static byte[][] changedselector;

	private static final byte[][] CATEGORYNAMES = {
		{22, 26, 39, 29, 44},              // Wands
		{15, 26, 28, 45, 44},              // Pacts
		{3, 26, 32, 32, 30, 43, 44},       // Daggers
		{2, 33, 26, 37, 34, 28, 30, 44}    // Chalices
	};

	private static final int[] maxY = {
		3,         // Four equipment categories
		count - 1, // Inventory
		0          // Play
	};

	private static byte[][] changepalletlocal(byte[][] texture, int offset) {
		byte[][] changed = new byte[texture.length][];
		for(int i = 0; i < texture.length; i++) {
			changed[i] = new byte[texture[i].length];
			for(int j = 0; j < texture[i].length; j++) {
				int value = texture[i][j] & 0xFF;
				int high = (value >> 4) & 0x0F;
				int low = value & 0x0F;
				if(high != 0)
					high += offset;
				if(low != 0)
					low += offset;
				changed[i][j] = (byte)((high << 4) | low);
			}
		}
		return changed;
	}

	private static void setLoadoutPalettes() {
		spriteLoader.setPalette(0, loadouttextures.LAYER0FRILL);
		spriteLoader.setPalette(1, systemTextures.CHARCOLOR);
		spriteLoader.setPalette(3, loadouttextures.EQUIPMENTEQUIPED);
		spriteLoader.setPalette(4, loadouttextures.EQUIPMENTEQUIPED);

		palettesSet = true;
	}

	private static void drawfrill(Window window) {
		int temp = 0;
		for(int x = 0; x <= 8; x++) {
			spriteLoader.drawtexture(window, 0, loadouttextures.ABOVEEQUIPMENTTYPE, x, 88 + (x * 16), 0, 100);
		}
		for(int y = 0; y < 3; y++) {
			for(int x = 0; x < 3; x++) {
				spriteLoader.drawtexture(window, 0, changed, temp, 136 + (x * 16), 80 + (y * 16), 100);
				temp++;
			}
		}
	}

	private static void drawequipmentbox(Window window) {
		spriteLoader.drawtexture(window, 3, loadouttextures.EQUPMENTSECTEDICON, 0, 64, 48, 100);
	}

	private static void drawname(Window window) {
		if(count == 0)
			return;
		loadoutdata.wand selected = unlocked[LocationIndicatorWands];
		int width = selected.NAME.length * 16;
		int startX = Math.max(0, (320 - width) / 2);
		utility.drawText(selected.NAME, window, startX, 152, 320, 170);
	}

	private static void drawcategory(Window window) {
		if(y < 0 || y >= CATEGORYNAMES.length)
			return;

		byte[] name = CATEGORYNAMES[y];
		int width = name.length * 16;
		int startX = Math.max(0, (320 - width) / 2);

		int leftX = startX - 16;
		int rightX = startX + width;

		utility.drawText(name, window, startX, 24, 320, 42);

		for(int i = 0; i < 2; i++) {
			spriteLoader.drawtexture(window, 0, changedselector, i * 2, leftX, 16 + (i * 16), 100);
			spriteLoader.drawtexture(window, 0, changedselector, (i * 2) + 1, rightX, 16 + (i * 16), 100);
		}
	}

	private static void drawdescription(Window window) {
		if(count == 0)
			return;

		loadoutdata.wand selected = unlocked[LocationIndicatorWands];
		utility.drawText(selected.DESCRIPTION, window, 16, 180, 304, 234);
	}

	public static int getLayer(int section) {
		return section == x ? 4 : 0;
	}
	
	public static void listener() {
		x = utility.singlebuttonupdown(x, 2);
		switch(x) {
			// Equipment category
			case 0:
				y = utility.singlebuttonleftright(y, maxY[0]);
				break;
			// Equipment carousel
			case 1:
				if(!changing && count > 0) {
					oldlocation = LocationIndicatorWands;
					LocationIndicatorWands = utility.singlebuttonleftright(LocationIndicatorWands, maxY[1]);
					if(oldlocation != LocationIndicatorWands) {
						direction = oldlocation > LocationIndicatorWands ? 0 : 1;
						animationX = direction == 0 ? -16 : 16;
						changing = true;
					}
					selectedWand = LocationIndicatorWands;
				}
				break;
			// Play
			case 2:
				if(utility.enter())
					startingFadeOut = true;
				break;
		}
	}


	private static void updatecarousel() {
		if(!changing)
			return;

		if(animationX > 0)
			animationX--;
		else if(animationX < 0)
			animationX++;

		if(animationX == 0)
			changing = false;
	}

	private static void drawcarousel(Window window, int buffer, byte[][] texture, int textureid) {
		if(texture == null || count == 0)
			return;

		for(int i = 0; i < count; i++) {
			int xpis = 152 + (getPosition(i) * 16 + animationX);

			spriteLoader.drawtexture(window, buffer, texture, textureid, xpis, 96, 100);
		}
	}

	public static int getPosition(int i) {
		if(count == 0)
			return 0;

		int caeouselItemCount = count;
		int startingPostion = (i - LocationIndicatorWands + caeouselItemCount) % caeouselItemCount;

		int realPosition = CalculateCarouselPosition(startingPostion);

		return realPosition;
	}

	private static int CalculateCarouselPosition(int currentIndex) {
		int halfIndex = currentIndex / 2;

		return currentIndex % 2 == 0 ? halfIndex : -halfIndex - 1;
	}

	public static int getSelectedCategory() {
		return y;
	}

	public static int getSelectedWand() {
		return selectedWand;
	}

	public static void inventorydraw(Window window) {
		if(!palettesSet) {
			setLoadoutPalettes();
			changed = changepalletlocal(loadouttextures.SELECTITEMFRAME, 8);
			changedselector = changepalletlocal(loadouttextures.CATEGORY_SELECTER, 8);
		}

		if(!startingFadeOut)
			listener();

		updatecarousel();

		drawfrill(window);
		drawequipmentbox(window);
		drawcategory(window);
		drawname(window);
		drawdescription(window);

		// Draw carousel when equipment textures are available.

		window.compose();

		// Screen state
		if(startingFadeOut) {
			window.fadeOUT(window);
		} else if(main.firstrun != 1) {
			window.fadeIN(window);
		} else {
			window.repaint();
		}
	}
}