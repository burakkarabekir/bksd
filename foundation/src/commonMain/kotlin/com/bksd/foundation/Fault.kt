package com.bksd.foundation

/**
 * Root of the bksd error model. Every error a bksd module returns through
 * [Outcome] implements this interface. A Fault carries what a caller needs to
 * decide what to do next; it never carries display text.
 */
public interface Fault
