package cn.jystudio.bluetooth.tsc;

import android.graphics.Bitmap;
import android.util.Log;
import androidx.browser.trusted.sharing.ShareTarget;
import cn.jystudio.bluetooth.escpos.command.sdk.PrintPicture;
import com.facebook.imagepipeline.common.RotationOptions;
import com.google.zxing.common.StringUtils;
import java.io.UnsupportedEncodingException;
import java.util.Vector;
import okio.Utf8;
import org.apache.commons.io.IOUtils;

/* loaded from: classes.dex */
public class TscCommand {
    private static final String DEBUG_TAG = "TSCCommand";
    private Vector<Byte> Command;

    public enum FOOT {
        F2(0),
        F5(1);

        private final int value;

        FOOT(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum SPEED {
        SPEED1DIV5(1.5f),
        SPEED2(2.0f),
        SPEED3(3.0f),
        SPEED4(4.0f);

        private final float value;

        SPEED(float f) {
            this.value = f;
        }

        public float getValue() {
            return this.value;
        }
    }

    public enum READABLE {
        DISABLE(0),
        EANBLE(1);

        private final int value;

        READABLE(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum BITMAP_MODE {
        OVERWRITE(0),
        OR(1),
        XOR(2);

        private final int value;

        BITMAP_MODE(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum DENSITY {
        DNESITY0(0),
        DNESITY1(1),
        DNESITY2(2),
        DNESITY3(3),
        DNESITY4(4),
        DNESITY5(5),
        DNESITY6(6),
        DNESITY7(7),
        DNESITY8(8),
        DNESITY9(9),
        DNESITY10(10),
        DNESITY11(11),
        DNESITY12(12),
        DNESITY13(13),
        DNESITY14(14),
        DNESITY15(15);

        private final int value;

        DENSITY(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum DIRECTION {
        FORWARD(0),
        BACKWARD(1);

        private final int value;

        DIRECTION(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum CODEPAGE {
        PC437(437),
        PC850(850),
        PC852(852),
        PC860(860),
        PC863(863),
        PC865(865),
        WPC1250(1250),
        WPC1252(1252),
        WPC1253(1253),
        WPC1254(1254);

        private final int value;

        CODEPAGE(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum FONTMUL {
        MUL_1(1),
        MUL_2(2),
        MUL_3(3),
        MUL_4(4),
        MUL_5(5),
        MUL_6(6),
        MUL_7(7),
        MUL_8(8),
        MUL_9(9),
        MUL_10(10);

        private final int value;

        FONTMUL(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum FONTTYPE {
        FONT_1("1"),
        FONT_2("2"),
        FONT_3("3"),
        FONT_4("4"),
        FONT_5("5"),
        FONT_6("6"),
        FONT_7("7"),
        FONT_8("8"),
        FONT_CHINESE("TSS24.BF2"),
        FONT_TAIWAN("TST24.BF2"),
        FONT_KOREAN("K");

        private final String value;

        FONTTYPE(String str) {
            this.value = str;
        }

        public String getValue() {
            return this.value;
        }
    }

    public enum ROTATION {
        ROTATION_0(0),
        ROTATION_90(90),
        ROTATION_180(RotationOptions.ROTATE_180),
        ROTATION_270(RotationOptions.ROTATE_270);

        private final int value;

        ROTATION(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    public enum BARCODETYPE {
        CODE128("128"),
        CODE128M("128M"),
        EAN128("EAN128"),
        ITF25("25"),
        ITF25C("25C"),
        CODE39("39"),
        CODE39C("39C"),
        CODE39S("39S"),
        CODE93("93"),
        EAN13("EAN13"),
        EAN13_2("EAN13+2"),
        EAN13_5("EAN13+5"),
        EAN8("EAN8"),
        EAN8_2("EAN8+2"),
        EAN8_5("EAN8+5"),
        CODABAR("CODA"),
        POST(ShareTarget.METHOD_POST),
        UPCA("EAN13"),
        UPCA_2("EAN13+2"),
        UPCA_5("EAN13+5"),
        UPCE("EAN13"),
        UPCE_2("EAN13+2"),
        UPCE_5("EAN13+5"),
        CPOST("CPOST"),
        MSI("MSI"),
        MSIC("MSIC"),
        PLESSEY("PLESSEY"),
        ITF14("ITF14"),
        EAN14("EAN14");

        private final String value;

        BARCODETYPE(String str) {
            this.value = str;
        }

        public String getValue() {
            return this.value;
        }
    }

    public enum ENABLE {
        ON("ON"),
        OFF("OFF");

        private final String value;

        ENABLE(String str) {
            this.value = str;
        }

        public String getValue() {
            return this.value;
        }
    }

    public enum EEC {
        LEVEL_L("L"),
        LEVEL_M("M"),
        LEVEL_Q("Q"),
        LEVEL_H("H");

        private final String value;

        EEC(String str) {
            this.value = str;
        }

        public String getValue() {
            return this.value;
        }
    }

    public TscCommand() {
        this.Command = null;
        this.Command = new Vector<>(4096, 1024);
    }

    public TscCommand(int i, int i2, int i3) {
        this.Command = null;
        this.Command = new Vector<>(4096, 1024);
        addSize(i, i2);
        addGap(i3);
    }

    public void clrCommand() {
        this.Command.clear();
    }

    private void addStrToCommand(String str) {
        byte[] bArr;
        if (str.equals("")) {
            return;
        }
        try {
            bArr = str.getBytes(StringUtils.GB2312);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            bArr = null;
        }
        for (byte b : bArr) {
            this.Command.add(Byte.valueOf(b));
        }
    }

    public void addGap(int i) {
        new String();
        addStrToCommand("GAP " + i + " mm,0 mm\r\n");
    }

    public void addSize(int i, int i2) {
        new String();
        addStrToCommand("SIZE " + i + " mm," + i2 + " mm\r\n");
    }

    public void addCashdrwer(FOOT foot, int i, int i2) {
        new String();
        addStrToCommand("CASHDRAWER " + foot.getValue() + "," + i + "," + i2 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addOffset(int i) {
        new String();
        addStrToCommand("OFFSET " + i + " mm\r\n");
    }

    public void addSpeed(SPEED speed) {
        new String();
        addStrToCommand("SPEED " + speed.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addDensity(DENSITY density) {
        new String();
        addStrToCommand("DENSITY " + density.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addDirection(DIRECTION direction) {
        new String();
        addStrToCommand("DIRECTION " + direction.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addReference(int i, int i2) {
        new String();
        addStrToCommand("REFERENCE " + i + "," + i2 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addShif(int i) {
        new String();
        addStrToCommand("SHIFT " + i + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addCls() {
        new String();
        addStrToCommand("CLS\r\n");
    }

    public void addFeed(int i) {
        new String();
        addStrToCommand("FEED " + i + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addBackFeed(int i) {
        new String();
        addStrToCommand("BACKFEED " + i + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addFormFeed() {
        new String();
        addStrToCommand("FORMFEED\r\n");
    }

    public void addHome() {
        new String();
        addStrToCommand("HOME\r\n");
    }

    public void addPrint(int i, int i2) {
        new String();
        addStrToCommand("PRINT " + i + "," + i2 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addCodePage(CODEPAGE codepage) {
        new String();
        addStrToCommand("CODEPAGE " + codepage.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addSound(int i, int i2) {
        new String();
        addStrToCommand("SOUND " + i + "," + i2 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addLimitFeed(int i) {
        new String();
        addStrToCommand("LIMITFEED " + i + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addSelfTest() {
        new String();
        addStrToCommand("SELFTEST\r\n");
    }

    public void addBar(int i, int i2, int i3, int i4) {
        new String();
        addStrToCommand("BAR " + i + "," + i2 + "," + i3 + "," + i4 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addText(int i, int i2, FONTTYPE fonttype, ROTATION rotation, FONTMUL fontmul, FONTMUL fontmul2, String str) {
        new String();
        addStrToCommand("TEXT " + i + "," + i2 + ",\"" + fonttype.getValue() + "\"," + rotation.getValue() + "," + fontmul.getValue() + "," + fontmul2.getValue() + ",\"" + str + "\"\r\n");
    }

    public void add1DBarcode(int i, int i2, BARCODETYPE barcodetype, int i3, int i4, int i5, READABLE readable, ROTATION rotation, String str) {
        new String();
        addStrToCommand("BARCODE " + i + "," + i2 + ",\"" + barcodetype.getValue() + "\"," + i3 + "," + readable.getValue() + "," + rotation.getValue() + "," + i5 + "," + i4 + ",\"" + str + "\"\r\n");
    }

    public void addQRCode(int i, int i2, EEC eec, int i3, ROTATION rotation, String str) {
        addStrToCommand("QRCODE " + i + "," + i2 + "," + eec.getValue() + "," + i3 + ",A," + rotation.getValue() + ",M2,S1,\"" + str + "\"\r\n");
    }

    public void addBitmap(int i, int i2, BITMAP_MODE bitmap_mode, int i3, Bitmap bitmap) {
        if (bitmap != null) {
            int i4 = ((i3 + 7) / 8) * 8;
            int height = (bitmap.getHeight() * i4) / bitmap.getWidth();
            Log.d("BMP", "bmp.getWidth() " + bitmap.getWidth());
            byte[] bitmapToBWPix = PrintPicture.bitmapToBWPix(PrintPicture.resizeImage(PrintPicture.toGrayscale(bitmap), i4, height));
            addStrToCommand("BITMAP " + i + "," + i2 + "," + (i4 / 8) + "," + (bitmapToBWPix.length / i4) + "," + bitmap_mode.getValue() + ",");
            byte[] pixToTscCmd = PrintPicture.pixToTscCmd(bitmapToBWPix);
            for (byte b : pixToTscCmd) {
                this.Command.add(Byte.valueOf(b));
            }
            Log.d(DEBUG_TAG, "codecontent" + pixToTscCmd);
            addStrToCommand(IOUtils.LINE_SEPARATOR_WINDOWS);
        }
    }

    public void addBox(int i, int i2, int i3, int i4) {
        new String();
        addStrToCommand("BAR " + i + "," + i2 + "," + i3 + "," + i4 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addErase(int i, int i2, int i3, int i4) {
        new String();
        addStrToCommand("ERASE " + i + "," + i2 + "," + i3 + "," + i4 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addReverse(int i, int i2, int i3, int i4) {
        new String();
        addStrToCommand("REVERSE " + i + "," + i2 + "," + i3 + "," + i4 + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public Vector<Byte> getCommand() {
        return this.Command;
    }

    public void queryPrinterType() {
        new String();
        addStrToCommand("~!T\r\n");
    }

    public void queryPrinterStatus() {
        this.Command.add((byte) 27);
        this.Command.add((byte) 33);
        this.Command.add(Byte.valueOf(Utf8.REPLACEMENT_BYTE));
    }

    public void resetPrinter() {
        this.Command.add((byte) 27);
        this.Command.add((byte) 33);
        this.Command.add((byte) 82);
    }

    public void queryPrinterLife() {
        new String();
        addStrToCommand("~!@\r\n");
    }

    public void queryPrinterMemory() {
        new String();
        addStrToCommand("~!A\r\n");
    }

    public void queryPrinterFile() {
        new String();
        addStrToCommand("~!F\r\n");
    }

    public void queryPrinterCodePage() {
        new String();
        addStrToCommand("~!I\r\n");
    }

    public void addPeel(ENABLE enable) {
        new String();
        addStrToCommand("SET PEEL " + enable.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addTear(ENABLE enable) {
        new String();
        addStrToCommand("SET TEAR " + enable.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addCutter(ENABLE enable) {
        new String();
        addStrToCommand("SET CUTTER " + enable.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }

    public void addPartialCutter(ENABLE enable) {
        new String();
        addStrToCommand("SET PARTIAL_CUTTER " + enable.getValue() + IOUtils.LINE_SEPARATOR_WINDOWS);
    }
}
