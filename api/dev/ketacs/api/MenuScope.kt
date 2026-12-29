package dev.ketacs.api

/**
 * Builds a menu: groups of keys that each run something, and options that
 * change what they do. See [ScriptScope.menu] and [CommandContext.showMenu].
 *
 * The block of a menu runs each time the menu opens, and once when the script
 * loads, to report mistakes such as a key that is used twice. So it only
 * describes the menu: what an entry does goes in its own block.
 */
class MenuScope {
    /**
     * One key of the menu.
     *
     * @property command the command the entry runs, or `null` when it has a block of its own.
     * @property stay whether the menu stays open after the entry ran.
     * @property enabled whether the entry can run now; the menu shows it gray when not.
     * @property help what F1 followed by the key shows.
     */
    class Entry(
        val key: String,
        val label: String,
        val command: String?,
        val stay: Boolean,
        val enabled: CommandContext.() -> Boolean,
        val help: String?,
        val action: suspend CommandContext.() -> Unit,
    )

    /** Entries under one title, shown as a column. */
    class Group(val title: String, val entries: List<Entry>)

    /** A setting of the menu, with a key of its own such as `-a`. Its value is remembered until the IDE closes. */
    sealed class Option(val key: String, val label: String, val help: String?) {
        /** The value as text, as the menu shows it. */
        abstract val text: String

        /** Whether the value is the one the option started with. */
        abstract val isDefault: Boolean

        /** Takes the value written as [text]; returns `false`, and changes nothing, when it is not a value. */
        abstract fun accept(text: String): Boolean

        /** Goes back to the value the option started with. */
        abstract fun reset()
    }

    /** An option that is on or off. */
    class Switch(key: String, label: String, private val default: Boolean, help: String?) : Option(key, label, help) {
        var isOn: Boolean = default
            private set

        override val text: String get() = if (isOn) "on" else "off"
        override val isDefault: Boolean get() = isOn == default

        override fun accept(text: String): Boolean {
            isOn = when (text) {
                "on" -> true
                "off" -> false
                else -> return false
            }
            return true
        }

        override fun reset() {
            isOn = default
        }
    }

    /** An option with a text the user types. */
    class TextOption(key: String, label: String, private val default: String, help: String?) : Option(key, label, help) {
        var value: String = default
            private set

        override val text: String get() = value
        override val isDefault: Boolean get() = value == default

        override fun accept(text: String): Boolean {
            value = text
            return true
        }

        override fun reset() {
            value = default
        }
    }

    /** An option with a whole number the user types. */
    class NumberOption(key: String, label: String, private val default: Int, help: String?) : Option(key, label, help) {
        var value: Int = default
            private set

        override val text: String get() = value.toString()
        override val isDefault: Boolean get() = value == default

        override fun accept(text: String): Boolean {
            value = text.trim().toIntOrNull() ?: return false
            return true
        }

        override fun reset() {
            value = default
        }
    }

    private val shownGroups = mutableListOf<Group>()
    private val shownOptions = mutableListOf<Option>()
    private val keys = mutableSetOf<String>()

    val groups: List<Group> get() = shownGroups.toList()
    val options: List<Option> get() = shownOptions.toList()

    /** Adds the entries of [block] under [title]. */
    fun group(title: String, block: GroupScope.() -> Unit) {
        requireLine(title, "group title")
        shownGroups += Group(title, GroupScope().apply(block).entries.toList())
    }

    /**
     * Adds an option that its [key] turns on and off, for example
     * `val amend = option("-a", "Amend")`. The entries read `amend.isOn`. An
     * option key is a `-` and one more character.
     */
    fun option(key: String, label: String, on: Boolean = false, help: String? = null): Switch =
        add(Switch(key, label, on, help))

    /** Adds an option whose [key] asks for a text, which the entries read as `value`. */
    fun option(key: String, label: String, default: String, help: String? = null): TextOption =
        add(TextOption(key, label, default, help))

    /** Adds an option whose [key] asks for a whole number, which the entries read as `value`. */
    fun option(key: String, label: String, default: Int, help: String? = null): NumberOption =
        add(NumberOption(key, label, default, help))

    private fun <T : Option> add(option: T): T {
        require(option.key.length == 2 && option.key[0] == '-' && isKey(option.key[1])) {
            "Write the option key ${option.key} as a - and one character, such as -a"
        }
        register(option.key, option.label)
        shownOptions += option
        return option
    }

    private fun register(key: String, label: String) {
        requireLine(label, "label for the key $key")
        require(keys.add(key)) { "The menu uses the key $key twice" }
    }

    private fun requireLine(text: String, what: String) =
        require(text.isNotBlank() && text.lines().size == 1) { "Expected a single line as $what" }

    private fun isKey(character: Char) = !character.isWhitespace() && !character.isISOControl() && character != '-'

    /** The entries of one group. A key is one character, and a capital letter is that letter with Shift. */
    inner class GroupScope {
        val entries = mutableListOf<Entry>()

        /**
         * Adds a [key] that runs [command], a command name or an `ide:`
         * action. With [stay] the menu stays open, so the key can be pressed
         * again. [enabled] is asked each time the menu shows, on the thread
         * of the user interface, so it must be quick.
         */
        fun key(
            key: String,
            label: String,
            command: String,
            stay: Boolean = false,
            enabled: CommandContext.() -> Boolean = { true },
            help: String? = null,
        ) = add(Entry(key, label, command, stay, enabled, help) { execute(command) })

        /** Adds a [key] that runs [action], as the body of a command. */
        fun key(
            key: String,
            label: String,
            stay: Boolean = false,
            enabled: CommandContext.() -> Boolean = { true },
            help: String? = null,
            action: suspend CommandContext.() -> Unit,
        ) = add(Entry(key, label, command = null, stay, enabled, help, action))

        private fun add(entry: Entry) {
            require(entry.key.length == 1 && isKey(entry.key[0])) {
                "Write the menu key ${entry.key} as one character other than -"
            }
            register(entry.key, entry.label)
            entries += entry
        }
    }
}
