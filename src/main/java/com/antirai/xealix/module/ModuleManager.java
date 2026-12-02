package com.antirai.xealix.module;

import com.antirai.xealix.module.visual.FullbrightModule;
import com.antirai.xealix.module.visual.NoFogModule;
import com.antirai.xealix.module.visual.StorageEspModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new FullbrightModule());
        modules.add(new NoFogModule());
        modules.add(new StorageEspModule());
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }
}
