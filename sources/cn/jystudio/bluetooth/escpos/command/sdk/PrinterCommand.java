package cn.jystudio.bluetooth.escpos.command.sdk;

import androidx.core.view.MotionEventCompat;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;

/* loaded from: classes.dex */
public class PrinterCommand {
    public static byte[] POS_Set_PrtInit() {
        return Command.ESC_Init;
    }

    public static byte[] POS_Set_LF() {
        return Command.LF;
    }

    public static byte[] POS_Set_PrtAndFeedPaper(int i) {
        if ((i > 255) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_J, Command.ESC_J.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_PrtSelfTest() {
        return Command.US_vt_eot;
    }

    public static byte[] POS_Set_Beep(int i, int i2) {
        if ((i2 < 1 || i2 > 9) || (i < 1 || i > 9)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_B_m_n, Command.ESC_B_m_n.length);
        copyOf[2] = (byte) i;
        copyOf[3] = (byte) i2;
        return copyOf;
    }

    public static byte[] POS_Set_Cut(int i) {
        if ((i > 255) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.GS_V_m_n, Command.GS_V_m_n.length);
        copyOf[3] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_Cashbox(int i, int i2, int i3) {
        if ((i3 > 255) || ((((i < 0 || i > 1) | (i2 < 0)) | (i2 > 255)) | (i3 < 0))) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_p, Command.ESC_p.length);
        copyOf[2] = (byte) i;
        copyOf[3] = (byte) i2;
        copyOf[4] = (byte) i3;
        return copyOf;
    }

    public static byte[] POS_Set_Absolute(int i) {
        if ((i > 65535) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_Absolute, Command.ESC_Absolute.length);
        copyOf[2] = (byte) (i % 256);
        copyOf[3] = (byte) (i / 256);
        return copyOf;
    }

    public static byte[] POS_Set_Relative(int i) {
        if ((i > 65535) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_Relative, Command.ESC_Relative.length);
        copyOf[2] = (byte) (i % 256);
        copyOf[3] = (byte) (i / 256);
        return copyOf;
    }

    public static byte[] POS_Set_LeftSP(int i) {
        if ((i > 255) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.GS_LeftSp, Command.GS_LeftSp.length);
        copyOf[2] = (byte) (i % 256);
        copyOf[3] = (byte) (i / 256);
        return copyOf;
    }

    public static byte[] POS_S_Align(int i) {
        if ((i < 0 || i > 2) && (i < 48 || i > 50)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_Align, Command.ESC_Align.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_PrintWidth(int i) {
        if ((i > 255) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.GS_W, Command.GS_W.length);
        copyOf[2] = (byte) (i % 256);
        copyOf[3] = (byte) (i / 256);
        return copyOf;
    }

    public static byte[] POS_Set_DefLineSpace() {
        return Command.ESC_Two;
    }

    public static byte[] POS_Set_LineSpace(int i) {
        if ((i > 255) || (i < 0)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_Three, Command.ESC_Three.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_CodePage(int i) {
        if (i > 255) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_t, Command.ESC_t.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Print_Text(String str, String str2, int i, int i2, int i3, int i4) {
        if (i >= 0 && i <= 255 && str != null && !"".equals(str) && str.length() >= 1) {
            try {
                byte[] bytes = str.getBytes(str2);
                byte[] copyOf = Arrays.copyOf(Command.GS_ExclamationMark, Command.GS_ExclamationMark.length);
                copyOf[2] = (byte) (new byte[]{0, 16, 32, 48}[i2] + new byte[]{0, 1, 2, 3}[i3]);
                byte[] copyOf2 = Arrays.copyOf(Command.ESC_t, Command.ESC_t.length);
                copyOf2[2] = (byte) i;
                byte[] copyOf3 = Arrays.copyOf(Command.ESC_M, Command.ESC_M.length);
                copyOf3[2] = (byte) i4;
                if (i == 0) {
                    return concatAll(copyOf, copyOf2, Command.FS_and, copyOf3, bytes);
                }
                return concatAll(copyOf, copyOf2, Command.FS_dot, copyOf3, bytes);
            } catch (UnsupportedEncodingException unused) {
            }
        }
        return null;
    }

    public static byte[] POS_Set_Bold(int i) {
        byte[] copyOf = Arrays.copyOf(Command.ESC_E, Command.ESC_E.length);
        byte[] copyOf2 = Arrays.copyOf(Command.ESC_G, Command.ESC_G.length);
        byte b = (byte) i;
        copyOf[2] = b;
        copyOf2[2] = b;
        return concatAll(copyOf, copyOf2);
    }

    public static byte[] POS_Set_LeftBrace(int i) {
        byte[] copyOf = Arrays.copyOf(Command.ESC_LeftBrace, Command.ESC_LeftBrace.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_UnderLine(int i) {
        if (i < 0 || i > 2) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_Minus, Command.ESC_Minus.length);
        byte b = (byte) i;
        copyOf[2] = b;
        byte[] copyOf2 = Arrays.copyOf(Command.FS_Minus, Command.FS_Minus.length);
        copyOf2[2] = b;
        return concatAll(copyOf, copyOf2);
    }

    public static byte[] POS_Set_FontSize(int i, int i2) {
        if ((i2 > 7) || (((i < 0) | (i > 7)) | (i2 < 0))) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.GS_ExclamationMark, Command.GS_ExclamationMark.length);
        copyOf[2] = (byte) (new byte[]{0, 16, 32, 48, 64, 80, 96, 112}[i] + new byte[]{0, 1, 2, 3, 4, 5, 6, 7}[i2]);
        return copyOf;
    }

    public static byte[] POS_Set_Inverse(int i) {
        byte[] copyOf = Arrays.copyOf(Command.GS_B, Command.GS_B.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_Rotate(int i) {
        if (i < 0 || i > 1) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_V, Command.ESC_V.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] POS_Set_ChoseFont(int i) {
        if ((i < 0) || (i > 1)) {
            return null;
        }
        byte[] copyOf = Arrays.copyOf(Command.ESC_M, Command.ESC_M.length);
        copyOf[2] = (byte) i;
        return copyOf;
    }

    public static byte[] getQRCodeCommand(String str, int i, int i2, int i3) {
        if (((i < 0) | (i > 19) | (i2 < 0) | (i2 > 3) | (i3 < 1)) || (i3 > 8)) {
            return null;
        }
        try {
            byte[] bytes = str.getBytes("GBK");
            byte[] bArr = new byte[bytes.length + 7];
            bArr[0] = 27;
            bArr[1] = 90;
            bArr[2] = (byte) i;
            bArr[3] = (byte) i2;
            bArr[4] = (byte) i3;
            bArr[5] = (byte) (bytes.length & 255);
            bArr[6] = (byte) ((bytes.length & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
            System.arraycopy(bytes, 0, bArr, 7, bytes.length);
            return bArr;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] getBarCodeCommand(String str, int i, int i2, int i3, int i4, int i5) {
        if (((i < 65) | (i > 73) | (i2 < 2) | (i2 > 6) | (i3 < 1) | (i3 > 255)) || (str.length() == 0)) {
            return null;
        }
        try {
            byte[] bytes = str.getBytes("GBK");
            byte[] bArr = new byte[bytes.length + 16];
            bArr[0] = 29;
            bArr[1] = 119;
            bArr[2] = (byte) i2;
            bArr[3] = 29;
            bArr[4] = 104;
            bArr[5] = (byte) i3;
            bArr[6] = 29;
            bArr[7] = 102;
            bArr[8] = (byte) (i4 & 1);
            bArr[9] = 29;
            bArr[10] = 72;
            bArr[11] = (byte) (3 & i5);
            bArr[12] = 29;
            bArr[13] = 107;
            bArr[14] = (byte) i;
            bArr[15] = (byte) bytes.length;
            System.arraycopy(bytes, 0, bArr, 16, bytes.length);
            return bArr;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] POS_Set_Font(String str, int i, int i2, int i3, int i4) {
        if (((str.length() == 0) | (i3 < 0) | (i3 > 4) | (i4 < 0) | (i4 > 4) | (i2 < 0)) || (i2 > 1)) {
            return null;
        }
        try {
            byte[] bytes = str.getBytes("GBK");
            byte[] bArr = new byte[bytes.length + 9];
            bArr[0] = 27;
            bArr[1] = 69;
            bArr[2] = (byte) i;
            bArr[3] = 27;
            bArr[4] = 77;
            bArr[5] = (byte) i2;
            bArr[6] = 29;
            bArr[7] = 33;
            bArr[8] = (byte) (new byte[]{0, 16, 32, 48}[i3] + new byte[]{0, 1, 2, 3}[i4]);
            System.arraycopy(bytes, 0, bArr, 9, bytes.length);
            return bArr;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] concatAll(byte[] bArr, byte[]... bArr2) {
        int length = bArr.length;
        for (byte[] bArr3 : bArr2) {
            length += bArr3.length;
        }
        byte[] copyOf = Arrays.copyOf(bArr, length);
        int length2 = bArr.length;
        for (byte[] bArr4 : bArr2) {
            System.arraycopy(bArr4, 0, copyOf, length2, bArr4.length);
            length2 += bArr4.length;
        }
        return copyOf;
    }
}
