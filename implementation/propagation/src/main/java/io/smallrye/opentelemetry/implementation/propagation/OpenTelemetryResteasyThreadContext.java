package io.smallrye.opentelemetry.implementation.propagation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

import jakarta.ws.rs.ext.Provider;

import org.jboss.resteasy.spi.concurrent.ThreadContext;

import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;

@Provider
public class OpenTelemetryResteasyThreadContext implements ThreadContext<Map<String, Object>> {
    private final ThreadLocal<Deque<Scope>> scopes = new ThreadLocal<>();

    @Override
    public Map<String, Object> capture() {
        return Map.of("context", Context.current());
    }

    @Override
    public void push(final Map<String, Object> context) {
        Deque<Scope> stack = scopes.get();
        if (stack == null) {
            stack = new ArrayDeque<>();
            scopes.set(stack);
        }
        stack.push(((Context) context.get("context")).makeCurrent());
    }

    @Override
    public void reset(final Map<String, Object> context) {
        final Deque<Scope> stack = scopes.get();
        if (stack == null) {
            return;
        }
        final Scope scope = stack.pop();
        if (stack.isEmpty()) {
            scopes.remove();
        }
        scope.close();
    }
}
