package com.mauridev.sanna;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class MauriAsistTest {
    @Test public void thresholdClassifiesOnlyAboveLimit(){assertFalse(MessageClassifier.isLong("hola",4));assertTrue(MessageClassifier.isLong("hola!",4));}
    @Test public void compatibleModelsOnlyGenerateContent(){
        List<GeminiModels.Model> in=Arrays.asList(new GeminiModels.Model("models/a",Arrays.asList("generateContent")),new GeminiModels.Model("models/b",Arrays.asList("embedContent")));
        assertEquals(1,GeminiModels.compatible(in).size());
        assertEquals("models/a",GeminiModels.compatible(in).get(0).name);
    }
    @Test public void fallbackDoesNotClaimFullChat(){assertTrue(MessageClassifier.localFallback("un mensaje muy largo",5).contains("vista previa"));}
}
