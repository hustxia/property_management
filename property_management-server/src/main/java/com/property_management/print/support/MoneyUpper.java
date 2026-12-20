package com.property_management.print.support;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * 金额大写（人民币）转换：零、壹、贰…分、角、元、拾、佰、仟、万、亿。
 *
 * <p>约定：金额由后端数据装载计算，模板只展示；四舍五入到分。
 * 用例：0.00→零元整、311.40→叁佰壹拾壹元肆角整、1001.01→壹仟零壹元零壹分、100000→壹拾万元整。
 */
public final class MoneyUpper {

    private static final char[] DIGITS = {'零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖'};
    private static final String[] UNITS = {"", "拾", "佰", "仟"};
    private static final String[] BIG_UNITS = {"", "万", "亿", "万亿"};

    private MoneyUpper() {
    }

    public static String toChinese(BigDecimal amount) {
        if (amount == null) {
            return "零元整";
        }
        boolean negative = amount.signum() < 0;
        BigDecimal abs = amount.abs().setScale(2, RoundingMode.HALF_UP);
        BigInteger cents = abs.movePointRight(2).toBigIntegerExact();
        BigInteger[] qr = cents.divideAndRemainder(BigInteger.valueOf(100));
        BigInteger intPart = qr[0];
        int jiao = qr[1].intValue() / 10;
        int fen = qr[1].intValue() % 10;

        StringBuilder sb = new StringBuilder();
        if (negative && cents.signum() > 0) {
            sb.append('负');
        }
        boolean hasInt = intPart.signum() > 0;
        if (hasInt) {
            sb.append(intToChinese(intPart)).append('元');
        }
        if (jiao == 0 && fen == 0) {
            if (!hasInt) {
                return sb.append("零元整").toString();
            }
            return sb.append('整').toString();
        }
        if (!hasInt) {
            sb.append("零元");
        }
        if (jiao > 0) {
            sb.append(DIGITS[jiao]).append('角');
        } else {
            // 有元有分、角位为零：角位补「零」，如 1001.01 → 壹仟零壹元零壹分
            sb.append('零');
        }
        if (fen > 0) {
            sb.append(DIGITS[fen]).append('分');
        } else {
            sb.append('整');
        }
        return sb.toString();
    }

    /** 整数部分转大写：1001 → 壹仟零壹；100000 → 壹拾万；100000001 → 壹亿零壹 */
    static String intToChinese(BigInteger n) {
        if (n.signum() == 0) {
            return "零";
        }
        String s = n.toString();
        int len = s.length();
        StringBuilder sb = new StringBuilder();
        boolean zeroPending = false;
        for (int i = 0; i < len; i++) {
            int d = s.charAt(i) - '0';
            int pos = len - 1 - i;
            int unitInFour = pos % 4;
            int unitInBig = pos / 4;
            if (d == 0) {
                zeroPending = true;
            } else {
                if (zeroPending && sb.length() > 0) {
                    sb.append('零');
                }
                zeroPending = false;
                sb.append(DIGITS[d]).append(UNITS[unitInFour]);
            }
            // 每级（个/万/亿/万亿）结束：该级有非零数字才补级名
            if (unitInFour == 0 && pos > 0) {
                int groupStart = Math.max(0, len - 1 - pos - 3);
                int groupEnd = len - 1 - pos;
                boolean groupNonZero = false;
                for (int k = groupStart; k <= groupEnd; k++) {
                    if (s.charAt(k) != '0') {
                        groupNonZero = true;
                        break;
                    }
                }
                if (groupNonZero) {
                    sb.append(BIG_UNITS[Math.min(unitInBig, BIG_UNITS.length - 1)]);
                }
            }
        }
        return sb.toString();
    }
}
