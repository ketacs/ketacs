command("greet", description = "Greet someone by name") {
    val name = argument ?: readString("Name: ", default = "World")
    message("Hello, $name!")
}
