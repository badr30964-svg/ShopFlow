import 'package:flutter/material.dart';

import 'app_shell.dart';
import 'page_header.dart';

class PageScaffold extends StatelessWidget {
  const PageScaffold({
    super.key,
    required this.route,
    required this.title,
    required this.child,
    this.subtitle,
    this.actions = const <Widget>[],
  });

  final String route;
  final String title;
  final String? subtitle;
  final List<Widget> actions;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return AppShell(
      currentRoute: route,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: <Widget>[
          PageHeader(title: title, subtitle: subtitle, actions: actions),
          const SizedBox(height: 20),
          child,
        ],
      ),
    );
  }
}
