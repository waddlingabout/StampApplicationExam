package se.waddlingabout.stamps.data.remote.api

/**
 * Annotation "@InjectAuth"
 * For api calls that need a token
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class InjectAuth