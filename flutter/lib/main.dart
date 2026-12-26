import 'package:flutter/material.dart';
import 'package:flutter/semantics.dart';

import 'app/app.dart';

void main() {
  if (const bool.fromEnvironment('ENABLE_SEMANTICS')) {
    WidgetsFlutterBinding.ensureInitialized();
    SemanticsBinding.instance.ensureSemantics();
  }
  runApp(const ShopFlowApp());
}
