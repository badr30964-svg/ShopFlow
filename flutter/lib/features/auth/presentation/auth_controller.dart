import 'package:flutter/foundation.dart';

import '../../../core/network/api_client.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/storage/session_store.dart';
import '../data/auth_service.dart';
import '../domain/app_user.dart';
import '../domain/session.dart';

class AuthController extends ChangeNotifier {
  AuthController({
    required ApiClient client,
    required AuthService authService,
    required SessionStore sessionStore,
  }) : _client = client,
       _authService = authService,
       _sessionStore = sessionStore {
    _client.onUnauthorized = _clear;
  }

  final ApiClient _client;
  final AuthService _authService;
  final SessionStore _sessionStore;

  Session? _session;
  bool _restoring = true;
  bool _submitting = false;
  String? _errorMessage;

  Session? get session => _session;

  AppUser? get user => _session?.user;

  bool get isAuthenticated => _session != null;

  bool get isManager => _session?.user.isManager ?? false;

  bool get restoring => _restoring;

  bool get submitting => _submitting;

  String? get errorMessage => _errorMessage;

  Future<void> restore() async {
    _restoring = true;
    notifyListeners();
    final stored = await _sessionStore.read();
    if (stored != null) {
      final session = Session.fromJson(stored);
      if (session.accessToken.isNotEmpty) {
        _session = session;
        _client.accessToken = session.accessToken;
      }
    }
    _restoring = false;
    notifyListeners();
  }

  Future<bool> signIn(String email, String password) async {
    _submitting = true;
    _errorMessage = null;
    notifyListeners();
    try {
      final session = await _authService.login(email.trim(), password);
      _session = session;
      _client.accessToken = session.accessToken;
      await _sessionStore.write(session.toJson());
      return true;
    } on ApiException catch (error) {
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<void> signOut() async {
    final current = _session;
    await _clear();
    if (current == null) {
      return;
    }
    try {
      await _authService.logout(current.refreshToken);
    } on ApiException {
      return;
    }
  }

  Future<void> _clear() async {
    _session = null;
    _client.accessToken = null;
    await _sessionStore.clear();
    notifyListeners();
  }
}
