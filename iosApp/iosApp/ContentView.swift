import SwiftUI
import Shared
import UIKit

@MainActor
final class IOSImageViewModel: ObservableObject {
    @Published private(set) var state: ImageState
    
    private let delegate: ImageViewModel
    private var watcher: Kotlinx_coroutines_coreDisposableHandle?
    
    init(delegate: ImageViewModel = ImageViewModel()) {
        self.delegate = delegate
        self.state = delegate.state.value as? ImageState
            ?? ImageState(imagePath: nil, isLoading: false, error: nil)
        
        watcher = StateFlowExtensionsKt.watchState(flow: delegate.state) { [weak self] (newState: Any?) in
            guard let self, let state = newState as? ImageState else { return }
            Task { @MainActor in
                self.state = state
            }
        }
        
        Task {
            try? await delegate.loadImageFromCache(key: "test_image")
        }
    }
    
    func loadImage() {
        Task {
            do {
                try await delegate.loadImage()
            } catch {
                // The Kotlin ViewModel already exposes errors via state
            }
        }
    }
    
    deinit {
        watcher?.dispose()
    }
}

struct ContentView: View {
    @StateObject private var viewModel = IOSImageViewModel()
    
    var body: some View {
        VStack(spacing: 20) {
            imageView
                .frame(width: 300, height: 200)
                .clipped()
                .cornerRadius(12)
            
            if viewModel.state.isLoading {
                ProgressView("Loading...")
            }
            
            if let error = viewModel.state.error {
                Text("Error: \(error)")
                    .foregroundColor(.red)
                    .multilineTextAlignment(.center)
            }
            
            Button("Load") {
                viewModel.loadImage()
            }
            .disabled(viewModel.state.isLoading)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding()
    }
    
    @ViewBuilder
    private var imageView: some View {
        if let path = viewModel.state.imagePath,
           let uiImage = UIImage(contentsOfFile: path) {
            Image(uiImage: uiImage)
                .resizable()
                .scaledToFill()
        } else {
            Image(systemName: "photo")
                .resizable()
                .scaledToFit()
                .foregroundColor(.secondary)
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
