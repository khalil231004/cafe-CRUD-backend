package org.acme;

import io.quarkus.runtime.annotations.Recorder;
import io.vertx.core.Handler;
import io.vertx.core.http.HttpServerRequest;

@Recorder
public class LocalHostFilterDisabler {
    public Handler<HttpServerRequest> disableFilter() {
        return request -> {};
    }
}

