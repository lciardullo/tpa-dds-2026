package ar.edu.utn.frba.observability;

/** Used by a resumable operation whose context is held by its existing session state. */
public interface TraceParentSource {
    String observationTraceParent();
}

