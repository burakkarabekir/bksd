package com.bksd.foundation

/** Carries a [Fault] through APIs that transport errors as exceptions. */
public class FaultException(
    public val fault: Fault,
) : Exception()
