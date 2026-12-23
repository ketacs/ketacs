command("format-and-save", description = "Dispatch format, then save, to the native actions") {
    // The two actions dispatch in order: each dispatch completes before the
    // next starts. A dispatch cannot wait for the action's background work.
    execute("ide:ReformatCode")
    execute("ide:SaveAll")
}
