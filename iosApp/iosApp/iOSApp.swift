import SwiftUI
import FirebaseCore
import Shared

@main
struct iOSApp: App {
    init() {
        FirebaseApp.configure()
        CrashReportingKt.reportUnhandledExceptions(crashReporter: CrashlyticsReporter())
        KoinKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
