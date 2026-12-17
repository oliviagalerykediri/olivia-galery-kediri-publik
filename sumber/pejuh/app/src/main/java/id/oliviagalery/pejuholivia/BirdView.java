package id.oliviagalery.pejuholivia;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Wujud burung versi 1.2 (pilihan Olivia): gambar asli Pejuh Garuda dan
 * Olivia AI emas keramik, dipecah jadi lapisan sayap kiri/kanan, ekor,
 * badan, dan kepala yang bergerak di engsel bahu/ekor/leher — bukan model
 * 3D versi 1.3. Gerakannya mengikuti referensi burung terbang asli
 * (slow-motion elang/macaw di YouTube & Cornell Lab): kepak turun lebar
 * bertenaga, kepak naik melipat, jeda meluncur (glide) sayap dihedral,
 * ekor mengembang jadi rem saat mendarat, kepala stabil melawan goyangan
 * badan, membelok miring (banking), hinggap sayap melipat.
 */
public class BirdView extends View {

    // pose, diisi OverlayService tiap frame
    public float wingAngle = 0f;    // derajat kepak: + sayap naik, - sayap turun
    public float wingFold = 0f;     // 0 terbang .. 1 hinggap (sayap melipat)
    public float wingTuck = 0f;     // lipatan sesaat saat kepak naik (upstroke)
    public float headTilt = 0f;     // derajat toleh miring kepala
    public float headYaw = 1f;      // skala X kepala (menoleh kiri/kanan)
    public float headBob = 0f;      // geser Y kepala (px, lawan gerak badan)
    public float tailAngle = 0f;    // derajat kibas ekor
    public float tailFan = 1f;      // skala X ekor (mengembang saat glide/rem)
    public float bodyPitch = 0f;    // derajat badan menukik/mendongak
    public float breathe = 1f;      // skala napas badan
    public float roll3d = 0f;       // miring belok / banking (derajat)

    private final Bitmap wingL, wingR, tail, body, head;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);

    // kotak ternormalisasi tiap lapisan pada gambar asli 378x384
    private static final float[] BOX_WL = {0.003f, 0.029f, 0.413f, 0.646f};
    private static final float[] BOX_WR = {0.587f, 0.029f, 0.997f, 0.643f};
    private static final float[] BOX_TAIL = {0.090f, 0.617f, 0.907f, 0.951f};
    private static final float[] BOX_BODY = {0.307f, 0.188f, 0.693f, 0.997f};
    private static final float[] BOX_HEAD = {0.365f, 0.068f, 0.622f, 0.323f};

    public BirdView(Context ctx, int drawable) {
        super(ctx);
        String nama = "";
        try { nama = ctx.getResources().getResourceEntryName(drawable); }
        catch (Exception ignored) {}
        boolean emas = nama.contains("olivia");
        wingL = load(ctx, emas ? R.drawable.olivia_ai_wing_l : R.drawable.pejuh_wing_l);
        wingR = load(ctx, emas ? R.drawable.olivia_ai_wing_r : R.drawable.pejuh_wing_r);
        tail = load(ctx, emas ? R.drawable.olivia_ai_tail : R.drawable.pejuh_tail);
        body = load(ctx, emas ? R.drawable.olivia_ai_body : R.drawable.pejuh_body);
        head = load(ctx, emas ? R.drawable.olivia_ai_head : R.drawable.pejuh_head);
        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    private Bitmap load(Context ctx, int id) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        return BitmapFactory.decodeResource(ctx.getResources(), id, o);
    }

    private void layer(Canvas c, Bitmap bmp, float[] box, float w, float h,
                       float pivotX, float pivotY, float rotateDeg,
                       float scaleX, float scaleY, float dy) {
        if (bmp == null) return;
        RectF dst = new RectF(box[0] * w, box[1] * h, box[2] * w, box[3] * h);
        c.save();
        c.translate(pivotX * w, pivotY * h + dy);
        c.rotate(rotateDeg);
        c.scale(scaleX, scaleY);
        c.translate(-pivotX * w, -pivotY * h);
        c.drawBitmap(bmp, null, dst, paint);
        c.restore();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        if (w < 4 || h < 4) return;

        // bayangan lembut di bawah
        shadow.setColor(Color.BLACK);
        shadow.setAlpha(46);
        float sw = w * (0.30f + 0.08f * wingFold);
        c.drawOval(new RectF(w / 2f - sw, h * 0.90f, w / 2f + sw, h * 0.985f), shadow);

        c.save();
        c.translate(w / 2f, h * 0.55f);
        c.rotate(roll3d);                       // banking saat membelok
        c.translate(-w / 2f, -h * 0.55f);

        float fold = wingFold;
        float tuck = wingTuck * (1f - fold);
        // ekor dulu (paling belakang): mengibas + mengembang jadi rem/kemudi
        layer(c, tail, BOX_TAIL, w, h, 0.50f, 0.66f,
                tailAngle, tailFan, 1f + (tailFan - 1f) * 0.5f, 0f);
        // sayap: kepak di engsel bahu; naik = melipat sedikit (upstroke),
        // hinggap = menyapu turun merapat ke badan
        float wingScaleX = (1f - 0.20f * fold) * (1f - 0.13f * tuck);
        float wingScaleY = 1f - 0.06f * fold;
        layer(c, wingL, BOX_WL, w, h, 0.37f, 0.32f,
                wingAngle - 40f * fold - 14f * tuck, wingScaleX, wingScaleY, 0f);
        layer(c, wingR, BOX_WR, w, h, 0.63f, 0.32f,
                -wingAngle + 40f * fold + 14f * tuck, wingScaleX, wingScaleY, 0f);
        // badan menutup pangkal sayap; napas + anggukan menukik/mendongak
        layer(c, body, BOX_BODY, w, h, 0.50f, 0.55f,
                bodyPitch * 0.55f, breathe, 2f - breathe, 0f);
        // kepala di atas: menoleh cepat, stabil melawan bob badan
        layer(c, head, BOX_HEAD, w, h, 0.50f, 0.28f,
                headTilt - bodyPitch * 0.35f, headYaw, 1f, headBob);
        c.restore();
    }
}
