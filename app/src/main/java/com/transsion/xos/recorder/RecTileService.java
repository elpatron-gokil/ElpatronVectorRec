package com.transsion.xos.recorder;

import android.content.Intent;
import android.service.quicksettings.*;

public class RecTileService extends TileService {
    @Override
    public void onStartListening() { super.onStartListening(); update(); }
    @Override
    public void onClick() {
        super.onClick();
        sendBroadcast(new Intent("com.transsion.xos.recorder.ACTION_TOGGLE"));
        try { Thread.sleep(350); } catch (Exception ignored) {}
        update();
    }
    private void update() {
        Tile t = getQsTile();
        if (t == null) return;
        boolean rec = MainActivity.isRecording();
        t.setState(rec ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setLabel(rec ? "Hentikan" : "Perekam Layar");
        t.updateTile();
    }
}
