package cn.jystudio.bluetooth.escpos;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import cn.jystudio.bluetooth.BluetoothService;
import cn.jystudio.bluetooth.BluetoothServiceStateObserver;
import cn.jystudio.bluetooth.escpos.command.sdk.Command;
import cn.jystudio.bluetooth.escpos.command.sdk.PrintPicture;
import cn.jystudio.bluetooth.escpos.command.sdk.PrinterCommand;
import com.facebook.react.bridge.Callback;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.bridge.ReadableArray;
import com.facebook.react.bridge.ReadableMap;
import com.facebook.react.uimanager.ViewProps;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.lang.Character;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

/* loaded from: classes.dex */
public class RNBluetoothEscposPrinterModule extends ReactContextBaseJavaModule implements BluetoothServiceStateObserver {
    private static final String TAG = "BluetoothEscposPrinter";
    public static final int WIDTH_58 = 384;
    public static final int WIDTH_80 = 576;
    private int deviceWidth;
    private BluetoothService mService;
    private final ReactApplicationContext reactContext;

    @Override // cn.jystudio.bluetooth.BluetoothServiceStateObserver
    public void onBluetoothServiceStateChanged(int i, Map<String, Object> map) {
    }

    public RNBluetoothEscposPrinterModule(ReactApplicationContext reactApplicationContext, BluetoothService bluetoothService) {
        super(reactApplicationContext);
        this.deviceWidth = 384;
        this.reactContext = reactApplicationContext;
        this.mService = bluetoothService;
        bluetoothService.addStateObserver(this);
    }

    @Override // com.facebook.react.bridge.NativeModule
    public String getName() {
        return TAG;
    }

    @Override // com.facebook.react.bridge.BaseJavaModule
    @Nullable
    public Map<String, Object> getConstants() {
        HashMap hashMap = new HashMap();
        hashMap.put("width58", 384);
        hashMap.put("width80", Integer.valueOf(WIDTH_80));
        return hashMap;
    }

    @ReactMethod
    public void printerInit(Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_PrtInit())) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printAndFeed(int i, Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_PrtAndFeedPaper(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printerLeftSpace(int i, Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_LeftSP(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printerLineSpace(int i, Promise promise) {
        byte[] POS_Set_DefLineSpace = PrinterCommand.POS_Set_DefLineSpace();
        if (i > 0) {
            POS_Set_DefLineSpace = PrinterCommand.POS_Set_LineSpace(i);
        }
        if (POS_Set_DefLineSpace == null || !sendDataByte(POS_Set_DefLineSpace)) {
            promise.reject("COMMAND_NOT_SEND");
        } else {
            promise.resolve(null);
        }
    }

    @ReactMethod
    public void printerUnderLine(int i, Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_UnderLine(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printerAlign(int i, Promise promise) {
        Log.d(TAG, "Align:" + i);
        if (sendDataByte(PrinterCommand.POS_S_Align(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printText(String str, @Nullable ReadableMap readableMap, Promise promise) {
        int i;
        String str2;
        int i2;
        int i3;
        int i4;
        if (readableMap != null) {
            try {
                String string = readableMap.hasKey("encoding") ? readableMap.getString("encoding") : "GBK";
                int i5 = readableMap.hasKey("codepage") ? readableMap.getInt("codepage") : 0;
                int i6 = readableMap.hasKey("widthtimes") ? readableMap.getInt("widthtimes") : 0;
                i = readableMap.hasKey("heigthtimes") ? readableMap.getInt("heigthtimes") : 0;
                str2 = string;
                i2 = readableMap.hasKey("fonttype") ? readableMap.getInt("fonttype") : 0;
                int i7 = i5;
                i3 = i6;
                i4 = i7;
            } catch (Exception e) {
                promise.reject(e.getMessage(), e);
                return;
            }
        } else {
            str2 = "GBK";
            i4 = 0;
            i3 = 0;
            i = 0;
            i2 = 0;
        }
        if (sendDataByte(PrinterCommand.POS_Print_Text(str, str2, i4, i3, i, i2))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printColumn(ReadableArray readableArray, ReadableArray readableArray2, ReadableArray readableArray3, @Nullable ReadableMap readableMap, Promise promise) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        Iterator it;
        int shorter;
        String str;
        int i6;
        int i7;
        if (readableArray.size() != readableArray3.size() || readableArray.size() != readableArray2.size()) {
            promise.reject("COLUMN_WIDTHS_ALIGNS_AND_TEXTS_NOT_MATCH");
            return;
        }
        int i8 = 0;
        for (int i9 = 0; i9 < readableArray.size(); i9++) {
            i8 += readableArray.getInt(i9);
        }
        if (i8 > this.deviceWidth / 8) {
            promise.reject("COLUNM_WIDTHS_TOO_LARGE");
            return;
        }
        String str2 = "GBK";
        if (readableMap != null) {
            if (readableMap.hasKey("encoding")) {
                str2 = readableMap.getString("encoding");
            }
            i2 = readableMap.hasKey("codepage") ? readableMap.getInt("codepage") : 0;
            i3 = readableMap.hasKey("widthtimes") ? readableMap.getInt("widthtimes") : 0;
            i4 = readableMap.hasKey("heigthtimes") ? readableMap.getInt("heigthtimes") : 0;
            i = readableMap.hasKey("fonttype") ? readableMap.getInt("fonttype") : 0;
        } else {
            i = 0;
            i2 = 0;
            i3 = 0;
            i4 = 0;
        }
        Log.d(TAG, "encoding: " + str2);
        ArrayList arrayList = new ArrayList();
        int i10 = 0;
        while (i10 < readableArray.size()) {
            int i11 = readableArray.getInt(i10);
            int i12 = i11 - 1;
            String copyValueOf = String.copyValueOf(readableArray3.getString(i10).toCharArray());
            ArrayList arrayList2 = new ArrayList();
            int i13 = i;
            int i14 = i4;
            String str3 = "";
            int i15 = 0;
            int i16 = 0;
            int i17 = 0;
            while (true) {
                i5 = i3;
                if (i16 >= copyValueOf.length()) {
                    break;
                }
                char charAt = copyValueOf.charAt(i16);
                if (isChinese(charAt)) {
                    str = copyValueOf;
                    i6 = 2;
                    i7 = 2;
                } else {
                    str = copyValueOf;
                    i6 = 2;
                    i7 = 1;
                }
                if (i7 == i6) {
                    i15++;
                }
                str3 = str3 + charAt;
                int i18 = i17 + i7;
                if (i18 < i12) {
                    i17 = i18;
                } else {
                    arrayList2.add(new ColumnSplitedString(i15, str3));
                    str3 = "";
                    i15 = 0;
                    i17 = 0;
                }
                i16++;
                i3 = i5;
                copyValueOf = str;
            }
            if (str3.length() > 0) {
                arrayList2.add(new ColumnSplitedString(i15, str3));
            }
            int i19 = readableArray2.getInt(i10);
            ArrayList arrayList3 = new ArrayList();
            Iterator it2 = arrayList2.iterator();
            while (it2.hasNext()) {
                ColumnSplitedString columnSplitedString = (ColumnSplitedString) it2.next();
                StringBuilder sb = new StringBuilder();
                for (int i20 = 0; i20 < i11 - columnSplitedString.getShorter(); i20++) {
                    sb.append(StringUtils.SPACE);
                }
                String str4 = columnSplitedString.getStr();
                if (i19 == 1) {
                    it = it2;
                    if (str4.length() < i12 - columnSplitedString.getShorter()) {
                        shorter = ((i12 - columnSplitedString.getShorter()) - str4.length()) / 2;
                        if (str4.length() + shorter > i12 - columnSplitedString.getShorter()) {
                            shorter--;
                        }
                        if (shorter >= 0) {
                            Log.d(TAG, "empty.replace(" + shorter + "," + (shorter + str4.length()) + "," + str4 + ")");
                            sb.replace(shorter, str4.length() + shorter, str4);
                            arrayList3.add(sb.toString());
                            it2 = it;
                            i19 = i19;
                        }
                        shorter = 0;
                        Log.d(TAG, "empty.replace(" + shorter + "," + (shorter + str4.length()) + "," + str4 + ")");
                        sb.replace(shorter, str4.length() + shorter, str4);
                        arrayList3.add(sb.toString());
                        it2 = it;
                        i19 = i19;
                    }
                } else {
                    it = it2;
                }
                if (i19 == 2 && str4.length() < i12 - columnSplitedString.getShorter()) {
                    shorter = (i12 - columnSplitedString.getShorter()) - str4.length();
                    Log.d(TAG, "empty.replace(" + shorter + "," + (shorter + str4.length()) + "," + str4 + ")");
                    sb.replace(shorter, str4.length() + shorter, str4);
                    arrayList3.add(sb.toString());
                    it2 = it;
                    i19 = i19;
                }
                shorter = 0;
                Log.d(TAG, "empty.replace(" + shorter + "," + (shorter + str4.length()) + "," + str4 + ")");
                sb.replace(shorter, str4.length() + shorter, str4);
                arrayList3.add(sb.toString());
                it2 = it;
                i19 = i19;
            }
            arrayList.add(arrayList3);
            i10++;
            i = i13;
            i4 = i14;
            i3 = i5;
        }
        int i21 = i;
        int i22 = i3;
        int i23 = i4;
        int i24 = 0;
        for (int i25 = 0; i25 < arrayList.size(); i25++) {
            List list = (List) arrayList.get(i25);
            if (list.size() > i24) {
                i24 = list.size();
            }
        }
        StringBuilder[] sbArr = new StringBuilder[i24];
        for (int i26 = 0; i26 < arrayList.size(); i26++) {
            List list2 = (List) arrayList.get(i26);
            for (int i27 = 0; i27 < i24; i27++) {
                if (sbArr[i27] == null) {
                    sbArr[i27] = new StringBuilder();
                }
                if (i27 < list2.size()) {
                    sbArr[i27].append((String) list2.get(i27));
                } else {
                    int i28 = readableArray.getInt(i26);
                    StringBuilder sb2 = new StringBuilder();
                    for (int i29 = 0; i29 < i28; i29++) {
                        sb2.append(StringUtils.SPACE);
                    }
                    sbArr[i27].append(sb2.toString());
                }
            }
        }
        for (int i30 = 0; i30 < i24; i30++) {
            sbArr[i30].append("\n\r");
            try {
            } catch (Exception e) {
                e = e;
            }
            try {
            } catch (Exception e2) {
                e = e2;
                e.printStackTrace();
            }
            if (!sendDataByte(PrinterCommand.POS_Print_Text(sbArr[i30].toString(), str2, i2, i22, i23, i21))) {
                try {
                    promise.reject("COMMAND_NOT_SEND");
                    return;
                } catch (Exception e3) {
                    e = e3;
                    e.printStackTrace();
                }
            }
        }
        promise.resolve(null);
    }

    @ReactMethod
    public void setWidth(int i) {
        this.deviceWidth = i;
    }

    @ReactMethod
    public void printPic(String str, @Nullable ReadableMap readableMap) {
        int i;
        int i2;
        if (readableMap != null) {
            i2 = readableMap.hasKey("width") ? readableMap.getInt("width") : 0;
            i = readableMap.hasKey(ViewProps.LEFT) ? readableMap.getInt(ViewProps.LEFT) : 0;
        } else {
            i = 0;
            i2 = 0;
        }
        int i3 = this.deviceWidth;
        if (i2 > i3 || i2 == 0) {
            i2 = i3;
        }
        byte[] decode = Base64.decode(str, 0);
        Bitmap decodeByteArray = BitmapFactory.decodeByteArray(decode, 0, decode.length);
        if (decodeByteArray != null) {
            byte[] POS_PrintBMP = PrintPicture.POS_PrintBMP(decodeByteArray, i2, 0, i);
            sendDataByte(Command.ESC_Init);
            sendDataByte(Command.LF);
            sendDataByte(POS_PrintBMP);
            sendDataByte(PrinterCommand.POS_Set_PrtAndFeedPaper(30));
            sendDataByte(PrinterCommand.POS_Set_Cut(1));
            sendDataByte(PrinterCommand.POS_Set_PrtInit());
        }
    }

    @ReactMethod
    public void selfTest(@Nullable Callback callback) {
        boolean sendDataByte = sendDataByte(PrinterCommand.POS_Set_PrtSelfTest());
        if (callback != null) {
            callback.invoke(Boolean.valueOf(sendDataByte));
        }
    }

    @ReactMethod
    public void rotate(int i, Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_Rotate(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void setBlob(int i, Promise promise) {
        if (sendDataByte(PrinterCommand.POS_Set_Bold(i))) {
            promise.resolve(null);
        } else {
            promise.reject("COMMAND_NOT_SEND");
        }
    }

    @ReactMethod
    public void printQRCode(String str, int i, int i2, Promise promise) {
        try {
            Log.i(TAG, "生成的文本：" + str);
            Hashtable hashtable = new Hashtable();
            hashtable.put(EncodeHintType.CHARACTER_SET, "utf-8");
            hashtable.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.forBits(i2));
            BitMatrix encode = new QRCodeWriter().encode(str, BarcodeFormat.QR_CODE, i, i, hashtable);
            int width = encode.getWidth();
            int height = encode.getHeight();
            System.out.println("w:" + width + "h:" + height);
            int[] iArr = new int[width * height];
            for (int i3 = 0; i3 < height; i3++) {
                for (int i4 = 0; i4 < width; i4++) {
                    if (encode.get(i4, i3)) {
                        iArr[(i3 * width) + i4] = -16777216;
                    } else {
                        iArr[(i3 * width) + i4] = -1;
                    }
                }
            }
            Bitmap createBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            createBitmap.setPixels(iArr, 0, width, 0, 0, width, height);
            if (sendDataByte(PrintPicture.POS_PrintBMP(createBitmap, i, 0, 0))) {
                promise.resolve(null);
            } else {
                promise.reject("COMMAND_NOT_SEND");
            }
        } catch (Exception e) {
            promise.reject(e.getMessage(), e);
        }
    }

    @ReactMethod
    public void printBarCode(String str, int i, int i2, int i3, int i4, int i5) {
        sendDataByte(PrinterCommand.getBarCodeCommand(str, i, i2, i3, i4, i5));
    }

    private boolean sendDataByte(byte[] bArr) {
        if (bArr == null || this.mService.getState() != 3) {
            return false;
        }
        this.mService.write(bArr);
        return true;
    }

    private static boolean isChinese(char c) {
        Character.UnicodeBlock of = Character.UnicodeBlock.of(c);
        return of == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS || of == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS || of == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A || of == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B || of == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION || of == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS || of == Character.UnicodeBlock.GENERAL_PUNCTUATION;
    }

    private static class ColumnSplitedString {
        private int shorter;
        private String str;

        public ColumnSplitedString(int i, String str) {
            this.shorter = i;
            this.str = str;
        }

        public int getShorter() {
            return this.shorter;
        }

        public String getStr() {
            return this.str;
        }
    }
}
