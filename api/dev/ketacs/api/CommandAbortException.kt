package dev.ketacs.api

/**
 * A user-facing command failure that the host shows as a plain message,
 * without a stack trace.
 *
 * Command bodies and the editor helpers throw it for every rejected
 * operation; the host runs the command, catches this exception and reports
 * its [message] to the user. Any other exception is reported as an internal
 * failure instead.
 */
class CommandAbortException(message: String) : RuntimeException(message)
