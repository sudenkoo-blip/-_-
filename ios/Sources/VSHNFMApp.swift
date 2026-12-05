import SwiftUI
import AVFoundation
import MediaPlayer

@main
struct VSHNFMApp: App {
    var body: some Scene {
        WindowGroup { RadioView() }
    }
}

struct RadioView: View {
    @StateObject private var radio = RadioPlayer()
    private let burgundy = Color(red: 0.19, green: 0.055, blue: 0.05)

    var body: some View {
        GeometryReader { geo in
            let coverSide = min(geo.size.width - 44, 270, geo.size.height * 0.30)
            ScrollView {
                VStack(spacing: 0) {
                    Text("VSHN.MEDIA  •  РАДІО ЗІНЬКІВЩИНИ")
                        .font(.system(size: 11, weight: .medium, design: .rounded))
                        .tracking(1.2).foregroundStyle(Color(red: 0.88, green: 0.76, blue: 0.72))
                        .frame(maxWidth: .infinity).padding(.top, 18).padding(.bottom, 10)

                    Image("VSHNCover")
                        .resizable().scaledToFit()
                        .frame(width: max(132, coverSide), height: max(132, coverSide))
                        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                        .shadow(color: .black.opacity(0.32), radius: 10, y: 5)
                        .padding(.bottom, 10)

                    Text("Вишня FM")
                        .font(.system(size: 20, weight: .bold, design: .rounded))
                        .foregroundStyle(.white)
                    Text("JUICY HITS  •  97.2 FM")
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .tracking(1.1).foregroundStyle(Color(red: 0.86, green: 0.74, blue: 0.71))
                        .padding(.top, 4).padding(.bottom, 22)

                    HStack(spacing: 22) {
                        Link(destination: URL(string: "https://t.me/vshn_media")!) {
                            CircleIcon(symbol: "paperplane.fill", colors: [Color(red: 0.26, green: 0.72, blue: 1), Color(red: 0, green: 0.44, blue: 0.86)], size: 58)
                        }
                        .accessibilityLabel("Telegram — відкрити канал Вишня FM")

                        Button { radio.toggle() } label: {
                            ZStack {
                                Circle().fill(LinearGradient(colors: [Color(red: 1, green: 0.59, blue: 0.36), Color(red: 0.96, green: 0.26, blue: 0.21), Color(red: 0.68, green: 0.05, blue: 0.14)], startPoint: .topLeading, endPoint: .bottomTrailing))
                                Circle().stroke(.white.opacity(0.42), lineWidth: 3)
                                Group {
                                    if radio.isPlaying {
                                        HStack(spacing: 7) {
                                            Capsule().frame(width: 7, height: 27)
                                            Capsule().frame(width: 7, height: 27)
                                        }
                                    } else {
                                        RoundedPlayTriangle().fill(LinearGradient(colors: [.white, Color(red: 0.91, green: 0.94, blue: 1)], startPoint: .top, endPoint: .bottom))
                                            .frame(width: 29, height: 33).shadow(color: .black.opacity(0.3), radius: 2, x: 1, y: 2)
                                    }
                                }.foregroundStyle(.white)
                            }
                            .frame(width: 82, height: 82)
                            .shadow(color: .black.opacity(0.3), radius: 9, y: 5)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(radio.isPlaying ? "Пауза" : "Відтворити радіо")

                        ShareLink(item: "Вишня FM 97.2 — JUICY HITS https://www.vshn.media/") {
                            CircleIcon(symbol: "square.and.arrow.up", colors: [Color.white.opacity(0.34), Color.white.opacity(0.10)], size: 54, outlined: true)
                        }
                        .accessibilityLabel("Поділитися посиланням на Вишня FM")
                    }
                    .padding(.bottom, 10)

                    AudioWaveform(isPlaying: radio.isPlaying)
                        .frame(height: 38)
                        .padding(.bottom, 5)
                        .accessibilityLabel("Анімована звукова хвиля VSHN FM")

                    Text(radio.status)
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(Color(red: 0.86, green: 0.75, blue: 0.72))
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity, minHeight: 26)
                        .padding(.bottom, 8)

                    Link(destination: URL(string: "https://www.vshn.media/")!) {
                        HStack(spacing: 6) {
                            Text("ВІДКРИТИ VSHN.MEDIA")
                            Image(systemName: "arrow.up.right")
                        }
                        .font(.system(size: 12, weight: .semibold, design: .rounded))
                        .tracking(0.8).foregroundStyle(.white)
                        .frame(width: 220, height: 42)
                        .background(Color(red: 0.19, green: 0.49, blue: 0.16), in: Capsule())
                    }
                    .padding(.top, 4).padding(.bottom, 20)
                }
                .frame(maxWidth: .infinity)
                .padding(.horizontal, 22)
                .frame(minHeight: geo.size.height)
            }
            .scrollIndicators(.hidden)
            .background(LinearGradient(colors: [Color(red: 0.19, green: 0.086, blue: 0.086), Color(red: 0.28, green: 0.059, blue: 0.051), Color(red: 0.106, green: 0.031, blue: 0.031)], startPoint: .top, endPoint: .bottom).ignoresSafeArea())
        }
        .preferredColorScheme(.dark)
    }
}

struct AudioWaveform: View {
    let isPlaying: Bool

    var body: some View {
        TimelineView(.animation(minimumInterval: 1.0 / 24.0, paused: !isPlaying)) { timeline in
            let time = timeline.date.timeIntervalSinceReferenceDate
            HStack(alignment: .center, spacing: 3) {
                ForEach(0..<31, id: \.self) { index in
                    let envelope = 0.22 + 0.78 * pow(
                        sin(Double.pi * Double(index + 1) / 32.0), 0.7
                    )
                    let pulse = 0.18 + 0.82 * (
                        0.5 + 0.5 * sin(time * 4.2 + Double(index) * 0.72)
                    )
                    Capsule()
                        .fill(
                            index % 3 == 0
                                ? Color(red: 1.0, green: 0.75, blue: 0.57)
                                : (index % 3 == 1
                                    ? Color(red: 1.0, green: 0.44, blue: 0.36)
                                    : Color(red: 0.88, green: 0.29, blue: 0.33))
                        )
                        .frame(width: 3, height: CGFloat(isPlaying ? 25 * envelope * pulse : 4))
                        .opacity(isPlaying ? 0.95 : 0.42)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}

struct CircleIcon: View {
    let symbol: String
    let colors: [Color]
    let size: CGFloat
    var outlined = false
    var body: some View {
        Image(systemName: symbol).font(.system(size: 21, weight: .semibold))
            .foregroundStyle(.white).frame(width: size, height: size)
            .background(LinearGradient(colors: colors, startPoint: .topLeading, endPoint: .bottomTrailing), in: Circle())
            .overlay(Circle().stroke(.white.opacity(outlined ? 0.52 : 0.68), lineWidth: outlined ? 1 : 2))
            .shadow(color: .black.opacity(0.24), radius: 5, y: 3)
    }
}

struct RoundedPlayTriangle: Shape {
    func path(in rect: CGRect) -> Path {
        let w = rect.width, h = rect.height
        var p = Path()
        p.move(to: CGPoint(x: w * 0.16, y: h * 0.06))
        p.addQuadCurve(to: CGPoint(x: w * 0.94, y: h * 0.50), control: CGPoint(x: w * 0.14, y: h * 0.00))
        p.addQuadCurve(to: CGPoint(x: w * 0.16, y: h * 0.94), control: CGPoint(x: w * 0.14, y: h))
        p.addQuadCurve(to: CGPoint(x: w * 0.16, y: h * 0.06), control: CGPoint(x: w * 0.20, y: h * 0.50))
        p.closeSubpath()
        return p
    }
}

@MainActor
final class RadioPlayer: ObservableObject {
    @Published var isPlaying = false
    @Published var status = "Натисни ▶, щоб слухати наживо"
    private var player: AVPlayer?
    private let stream = URL(string: "https://stream.vshn.media/source")!

    init() { configureRemoteControls() }

    func toggle() {
        if isPlaying { pause() } else { play() }
    }

    private func play() {
        do {
            try AVAudioSession.sharedInstance().setCategory(.playback, mode: .default, options: [])
            try AVAudioSession.sharedInstance().setActive(true)
        } catch {
            status = "Не вдалося активувати аудіо"
            return
        }
        if player == nil { player = AVPlayer(url: stream) }
        player?.play()
        isPlaying = true
        status = "Прямий ефір • Вишня FM"
        updateNowPlaying()
    }

    private func pause() {
        player?.pause()
        isPlaying = false
        status = "Відтворення призупинено"
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
    }

    private func configureRemoteControls() {
        let center = MPRemoteCommandCenter.shared()
        center.playCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.play() }
            return .success
        }
        center.pauseCommand.addTarget { [weak self] _ in
            Task { @MainActor in self?.pause() }
            return .success
        }
    }

    private func updateNowPlaying() {
        MPNowPlayingInfoCenter.default().nowPlayingInfo = [
            MPMediaItemPropertyTitle: "Вишня FM",
            MPMediaItemPropertyArtist: "JUICY HITS • 97.2 FM",
            MPMediaItemPropertyAlbumTitle: "Радіо Зіньківщини",
            MPNowPlayingInfoPropertyIsLiveStream: true
        ]
    }
}
