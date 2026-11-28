package ar.edu.utn.frba.observability;

/** Resolves persisted correlation for asynchronous business work. */
public interface OperationContextResolver {
    String traceParent(Object target, String method, Object[] arguments);
}

