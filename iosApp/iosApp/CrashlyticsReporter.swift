import FirebaseCrashlytics
import Shared

/// Records a crashing Kotlin exception's type, message and stack in Crashlytics.
/// Crashlytics reports the crash itself on its own; this adds what the crash alone can't show.
final class CrashlyticsReporter: CrashReporter {
    func recordFatalException(type: String, message: String, stackFrames: [String]) {
        let model = ExceptionModel(name: type, reason: message)
        model.stackTrace = stackFrames.map { StackFrame(symbol: $0, file: "", line: 0) }
        Crashlytics.crashlytics().record(exceptionModel: model)
    }
}
