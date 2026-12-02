import ComposeApp
import SwiftUI

private struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.mainViewController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

@main
struct GotowiApp: App {
    var body: some Scene {
        WindowGroup {
            // The shared Scaffold consumes the controller's safe-area insets.
            ComposeView()
                .ignoresSafeArea()
                .preferredColorScheme(.light)
        }
    }
}
