package dev.ketacs.api

/**
 * A built-in feature that `init.kts` turns on with [ScriptScope.use].
 * A feature exists only after init records `use(feature)` with
 * [UseScope.enabled] left true; every feature is a Kotlin object, exposed
 * as a top-level property so init refers to it by name with completion.
 */
sealed interface Feature {
    /** The stable identifier the script manager publishes for the feature. */
    val id: String
}

/** The `create-command` feature: creates and opens a new command script. */
object CreateCommand : Feature {
    override val id = "create-command"
}

/** The `copy-example` feature: copies a bundled example script into the root. */
object CopyExample : Feature {
    override val id = "copy-example"
}

/** The `standard-commands` feature: the bundled library of commands. */
object StandardCommands : Feature {
    override val id = "standard-commands"
}

/** The `emacs-keys` feature: the Emacs key bindings of the library, with shadow = true. */
object EmacsKeys : Feature {
    override val id = "emacs-keys"
}

/** The `create-command` feature under the name init uses. */
val createCommand: CreateCommand get() = CreateCommand

/** The `copy-example` feature under the name init uses. */
val copyExample: CopyExample get() = CopyExample

/** The `standard-commands` feature under the name init uses. */
val standardCommands: StandardCommands get() = StandardCommands

/** The `emacs-keys` feature under the name init uses. */
val emacsKeys: EmacsKeys get() = EmacsKeys

/**
 * The keywords every feature shares inside `use(feature) { }`. A feature's
 * own settings are extension properties on `UseScope<ThatFeature>`, so they
 * complete and type check only inside its block.
 */
class UseScope<F : Feature>(val feature: F) {
    /** Whether the feature is on; `use(f) { enabled = false }` keeps it off. */
    var enabled: Boolean = true

    /** Uses this feature only when [other] is used too; otherwise it is skipped with a warning. */
    fun after(other: Feature) { afterFeatures += other.id }

    /** The feature ids recorded by [after]. */
    val afterFeatures: MutableList<String> = mutableListOf()

    /** Runs [block] against the script once the feature is set up, only when the feature is used. */
    fun config(block: ScriptScope.() -> Unit) { configBlocks += block }

    /** The blocks recorded by [config], in call order. */
    val configBlocks: MutableList<ScriptScope.() -> Unit> = mutableListOf()

    /** Binds [command] to [keys] while this feature is used; same notation as ScriptScope.bind. */
    fun bind(keys: String, command: String) { bindings += keys to command }

    /** The bindings recorded by [bind], in call order. */
    val bindings: MutableList<Pair<String, String>> = mutableListOf()

    /**
     * The backing store for the feature's own settings, set through
     * extension properties such as [folder] on `UseScope<CreateCommand>`.
     * The script manager records a copy in the feature use it publishes.
     */
    val settings: MutableMap<String, Any?> = mutableMapOf()
}

/** The default folder a feature writes into: `commands/`. */
const val DEFAULT_FEATURE_FOLDER = "commands/"

/**
 * The folder create-command writes into; init also loads it with the
 * feature. Default `commands/`.
 */
var UseScope<CreateCommand>.folder: String
    @JvmName("getCreateCommandFolder")
    get() = settings["folder"] as? String ?: DEFAULT_FEATURE_FOLDER
    @JvmName("setCreateCommandFolder")
    set(value) {
        settings["folder"] = value
    }

/**
 * The folder copy-example writes into; init also loads it with the
 * feature. Default `commands/`.
 */
var UseScope<CopyExample>.folder: String
    @JvmName("getCopyExampleFolder")
    get() = settings["folder"] as? String ?: DEFAULT_FEATURE_FOLDER
    @JvmName("setCopyExampleFolder")
    set(value) {
        settings["folder"] = value
    }
