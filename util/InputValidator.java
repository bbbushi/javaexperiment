package util;

/**
 * 输入校验工具类。不可实例化。
 */
public final class InputValidator {
    private InputValidator() {
        // 防止实例化
    }

    /**
     * 检查字符串是否非空（trim 后不为空）
     */
    public static boolean isNonEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    /**
     * 检查是否为合法分数（0.0 - 100.0 之间的数字）
     */
    public static boolean isValidScore(String s) {
        if (!isNonEmpty(s)) {
            return false;
        }
        try {
            double score = Double.parseDouble(s.trim());
            return score >= 0.0 && score <= 100.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 解析分数，不合法时抛出异常
     */
    public static double parseScore(String s) throws NumberFormatException {
        double score = Double.parseDouble(s.trim());
        if (score < 0.0 || score > 100.0) {
            throw new NumberFormatException("分数必须在 0-100 之间，收到: " + score);
        }
        return score;
    }

    /**
     * 检查是否为合法学号（非空，只含字母数字和连字符）
     */
    public static boolean isValidId(String s) {
        if (!isNonEmpty(s)) {
            return false;
        }
        return s.trim().matches("[a-zA-Z0-9\\-]+");
    }
}
