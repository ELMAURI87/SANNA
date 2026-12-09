package com.mauridev.sanna;

import java.util.ArrayList;
import java.util.List;

public final class GeminiModels {
    private GeminiModels() {}
    public static class Model {
        public final String name;
        public final List<String> methods;
        public Model(String n, List<String> m) { name=n; methods=m; }
    }
    public static List<Model> compatible(List<Model> input) {
        List<Model> out = new ArrayList<>();
        for (Model model : input)
            if (model != null && model.name != null && model.methods != null && model.methods.contains("generateContent")) out.add(model);
        return out;
    }
}
