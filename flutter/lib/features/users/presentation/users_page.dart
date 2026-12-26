import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/app_table.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../../../shared/widgets/status_badge.dart';
import '../data/user_service.dart';
import '../domain/app_user_row.dart';

class UsersPage extends StatefulWidget {
  const UsersPage({super.key, required this.service});

  final UserService service;

  @override
  State<UsersPage> createState() => _UsersPageState();
}

class _UsersPageState extends State<UsersPage> {
  final _fullName = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();

  List<AppUserRow> _users = const <AppUserRow>[];
  String _role = 'CASHIER';
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _fullName.dispose();
    _email.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final users = await widget.service.list();
      if (!mounted) {
        return;
      }
      setState(() {
        _users = users;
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

  Future<void> _create() async {
    if (_fullName.text.trim().isEmpty ||
        _email.text.trim().isEmpty ||
        _password.text.length < 8) {
      setState(
        () =>
            _error = 'Name, email and a password of 8+ characters are required',
      );
      return;
    }
    try {
      await widget.service.create(
        fullName: _fullName.text.trim(),
        email: _email.text.trim(),
        password: _password.text,
        role: _role,
      );
      _fullName.clear();
      _email.clear();
      _password.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.users,
      title: 'Users',
      subtitle: 'Managers and cashiers who can sign in to ShopFlow.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (_error != null) ...<Widget>[
            ErrorBanner(message: _error!),
            const SizedBox(height: 16),
          ],
          AppCard(
            title: 'New user',
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                SizedBox(
                  width: 220,
                  child: TextField(
                    controller: _fullName,
                    decoration: const InputDecoration(labelText: 'Full name'),
                  ),
                ),
                SizedBox(
                  width: 220,
                  child: TextField(
                    controller: _email,
                    decoration: const InputDecoration(labelText: 'Email'),
                  ),
                ),
                SizedBox(
                  width: 200,
                  child: TextField(
                    controller: _password,
                    obscureText: true,
                    decoration: const InputDecoration(
                      labelText: 'Password',
                      helperText: 'At least 8 characters',
                    ),
                  ),
                ),
                SizedBox(
                  width: 160,
                  child: DropdownButtonFormField<String>(
                    initialValue: _role,
                    decoration: const InputDecoration(labelText: 'Role'),
                    items: const <DropdownMenuItem<String>>[
                      DropdownMenuItem<String>(
                        value: 'CASHIER',
                        child: Text('Cashier'),
                      ),
                      DropdownMenuItem<String>(
                        value: 'MANAGER',
                        child: Text('Manager'),
                      ),
                    ],
                    onChanged: (String? value) {
                      if (value == null) {
                        return;
                      }
                      setState(() => _role = value);
                    },
                  ),
                ),
                FilledButton(
                  onPressed: _create,
                  child: const Text('Create user'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _users.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>['NAME', 'EMAIL', 'ROLE', 'STATUS'],
                    rows: _users.map((AppUserRow user) {
                      return <Widget>[
                        Text(user.fullName),
                        Text(user.email),
                        Text(user.role),
                        StatusBadge(
                          label: user.active ? 'Active' : 'Inactive',
                          positive: user.active,
                        ),
                      ];
                    }).toList(),
                  ),
          ),
        ],
      ),
    );
  }
}
