import androidx.room.gradle.RoomExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** lib.room: Room with KSP. Exported schemas go to the module's schemas/ folder; commit them. */
class RoomLibPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            requireAndroid("lib.room")
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("androidx.room")

            extensions.configure<RoomExtension> {
                schemaDirectory("$projectDir/schemas")
            }

            addLibs(libConfiguration, "room", "room-ktx")
            addLibs("ksp", "room-compiler")
            addLibs("androidTestImplementation", "room-testing")
        }
    }
}
