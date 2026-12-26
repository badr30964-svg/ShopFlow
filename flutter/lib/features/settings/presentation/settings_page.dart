import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/utils/formatters.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/app_table.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/filter_field.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../data/settings_service.dart';
import '../domain/setting.dart';

class SettingsPage extends StatefulWidget {
  const SettingsPage({super.key, required this.service});

  final SettingsService service;

  @override
  State<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends State<SettingsPage> {
  final Map<String, TextEditingController> _values =
      <String, TextEditingController>{};

  List<Setting> _settings = const <Setting>[];
  List<AuditEntry> _audit = const <AuditEntry>[];
  String _action = '';
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    for (final TextEditingController controller in _values.values) {
      controller.dispose();
    }
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final settings = await widget.service.list();
      final audit = await widget.service.auditLogs(_action);
      if (!mounted) {
        return;
      }
      for (final Setting setting in settings) {
        final controller = _values.putIfAbsent(
          setting.key,
          () => TextEditingController(),
        );
        if (controller.text != setting.value) {
          controller.text = setting.value;
        }
      }
      setState(() {
        _settings = settings;
        _audit = audit;
        _loading = false;
      });
    } on ApiException catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _error = error.message;
        _loading = false;
      });
    }
  }

  Future<void> _save(Setting setting) async {
    try {
      await widget.service.update(
        setting.key,
        _values[setting.key]?.text.trim() ?? '',
      );
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.settings,
      title: 'Settings',
      subtitle: 'Shop configuration and the audit trail of changes.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (_error != null) ...<Widget>[
            ErrorBanner(message: _error!),
            const SizedBox(height: 16),
          ],
          AppCard(
            child: _loading
                ? const LoadingView()
                : AppTable(
                    columns: const <String>[
                      'SETTING',
                      'DESCRIPTION',
                      'VALUE',
                      'UPDATED AT',
                      '',
                    ],
                    rows: _settings.map((Setting setting) {
                      return <Widget>[
                        Text(setting.key),
                        Text(setting.description),
                        SizedBox(
                          width: 180,
                          child: TextField(
                            controller: _values[setting.key],
                            decoration: const InputDecoration(isDense: true),
                          ),
                        ),
                        Text(Formatters.dateTime(setting.updatedAt)),
                        TextButton(
                          onPressed: () => _save(setting),
                          child: const Text('Save'),
                        ),
                      ];
                    }).toList(),
                  ),
          ),
          const SizedBox(height: 16),
          AppCard(
            title: 'Audit log',
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                FilterField(
                  hint: 'Filter by action',
                  onChanged: (String value) {
                    _action = value;
                    _load();
                  },
                ),
                const SizedBox(height: 12),
                if (_audit.isEmpty)
                  const EmptyState(message: 'No audit entries yet.')
                else
                  AppTable(
                    columns: const <String>[
                      'ACTION',
                      'ENTITY',
                      'DETAILS',
                      'WHEN',
                    ],
                    rows: _audit.map((AuditEntry entry) {
                      return <Widget>[
                        Text(entry.action),
                        Text(entry.entityType),
                        Text(entry.details),
                        Text(Formatters.dateTime(entry.createdAt)),
                      ];
                    }).toList(),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
