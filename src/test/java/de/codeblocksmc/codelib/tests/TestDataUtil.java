package de.codeblocksmc.codelib.tests;

import de.codeblocksmc.codelib.util.DataUtil;
import org.junit.Test;

public class TestDataUtil {
    @Test
    public void testValidInt() {
        assert DataUtil.isValidInt("123");
        assert !DataUtil.isValidInt("abc");
        assert DataUtil.isValidIntList("123,456");
        assert !DataUtil.isValidIntList("123,abc");
        assert !DataUtil.isValidIntList("abc,123");
        assert DataUtil.isValidIntList("123,456,789");
        assert !DataUtil.isValidIntList("144;123,456");
    }
}
