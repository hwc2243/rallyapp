import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:rallymaster_compete/main.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  testWidgets('displays the RallyMaster Compete shell', (tester) async {
    SharedPreferences.setMockInitialValues({});
    await tester.pumpWidget(const RallyMasterCompeteApp());
    await tester.pumpAndSettle();

    expect(find.text('RallyMaster Compete'), findsWidgets);
    expect(find.byIcon(Icons.settings_outlined), findsOneWidget);
  });
}
