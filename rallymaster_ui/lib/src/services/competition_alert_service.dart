import 'package:audioplayers/audioplayers.dart';

/// Short, one-shot audible feedback for RallyMaster Compete controls.
class CompetitionAlertService {
  final AudioPlayer _player = AudioPlayer()
    ..audioCache = AudioCache(prefix: '');
  var _audioContextConfigured = false;

  Future<void> playCheckpointRecorded() =>
      _play('packages/rallymaster_ui/assets/sounds/checkpoint_ding.wav');

  Future<void> playFinishReached() =>
      _play('packages/rallymaster_ui/assets/sounds/finish_tada.wav');

  Future<void> _play(String asset) async {
    if (!_audioContextConfigured) {
      await _player.setAudioContext(
        AudioContext(
          iOS: AudioContextIOS(category: AVAudioSessionCategory.playback),
        ),
      );
      _audioContextConfigured = true;
    }
    await _player.stop();
    await _player.setReleaseMode(ReleaseMode.stop);
    await _player.play(AssetSource(asset), volume: 0.85);
  }

  Future<void> dispose() => _player.dispose();
}
