
val fabricMode = if(rootProject.hasProperty("antimony.fabric_mode")) rootProject.properties["antimony.fabric_mode"].toString().toBoolean() else false

if(fabricMode) {
    apply(plugin = "fabric-userdev")
} else {
    apply(plugin = "neoforge-userdev")
}