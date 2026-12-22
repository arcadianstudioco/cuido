import 'package:flutter_test/flutter_test.dart';
import 'package:cuido/theme.dart';

void main() {
  test('Cuido theme uses official colors', () {
    final theme = appTheme();
    expect(theme.colorScheme.primary, AppColors.coral);
    expect(theme.colorScheme.secondary, AppColors.green);
  });
}
