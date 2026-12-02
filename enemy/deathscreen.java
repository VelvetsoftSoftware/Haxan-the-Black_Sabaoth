public class deathscreen {

    private static boolean initialized = false;

    private static final byte[] YOUDEAD = {
        24, 40, 46, 72, 3, 30, 26, 29
    };

    private static void initialize() {
        spriteLoader.setPalette(1, systemTextures.CHARCOLOR);
        main.music.sendText("You Dead");

        initialized = true;
    }

    public static void YOUDEAD(Window window) {
        if(!initialized)
            initialize();

        java.util.Arrays.fill(
            window.getBuffer(0), 0xFF000000
        );

        utility.drawText(YOUDEAD, window, 96, 112, 320, 132);

        window.compose();
        window.repaint();

        if(utility.enter()) {
            initialized = false;
            level1.reset();
            main.firstrun = 0;
            main.gameState = 1;
        }
	}
    public static void gameplaychecks(Window window) {
        enemylogic.spawnenemies();
        enemyspawner.moveenemies();
        enemyspawner.updatecollision(window);

        utility.bulletcall(window, (byte)3);
        bulletdata.drawbullets(window, (byte)3);

        if(enemyspawner.playerhit(
            playermove.xplayer,
            playermove.yplayer + playermove.bobOffset
        )) {
            main.gameState = 5;
            return;
        }

        enemyspawner.drawenemies(window, (byte)3);
    }
}