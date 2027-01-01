package com.seed4j.engine.history;

import java.util.Collection;

record PersistedProjectHistory(Collection<PersistedProjectAction> actions) {}
