import 'dart:async';

import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';

import '../../../core/config/app_config.dart';
import '../../../core/network/api_client.dart';
import '../data/offline_queue.dart';

class ConnectivityController extends ChangeNotifier {
  ConnectivityController({
    required ApiClient client,
    required OfflineQueue queue,
  }) : _client = client,
       _queue = queue {
    _client.onConnectionLost = markOffline;
    check();
    _timer = Timer.periodic(const Duration(seconds: 30), (_) => check());
  }

  final ApiClient _client;
  final OfflineQueue _queue;
  late final Timer _timer;

  bool _online = true;
  int _pending = 0;
  bool _syncing = false;

  bool get online => _online;

  int get pending => _pending;

  bool get syncing => _syncing;

  Future<void> check() async {
    final dio = Dio(
      BaseOptions(
        baseUrl: AppConfig.apiBaseUrl,
        connectTimeout: const Duration(seconds: 5),
        receiveTimeout: const Duration(seconds: 5),
      ),
    );
    var reachable = false;
    try {
      await dio.get<dynamic>('/api/v1/products');
      reachable = true;
    } on DioException catch (error) {
      reachable = error.response != null;
    }
    final wasOnline = _online;
    _online = reachable;
    _pending = await _queue.count();
    notifyListeners();
    if (reachable && (!wasOnline || _pending > 0)) {
      await sync();
    }
  }

  Future<void> sync() async {
    if (_syncing) {
      return;
    }
    _syncing = true;
    notifyListeners();
    await _queue.sync(_client);
    _pending = await _queue.count();
    _syncing = false;
    notifyListeners();
  }

  Future<void> markOffline() async {
    _online = false;
    _pending = await _queue.count();
    notifyListeners();
  }

  Future<void> refreshPending() async {
    _pending = await _queue.count();
    notifyListeners();
  }

  @override
  void dispose() {
    _timer.cancel();
    super.dispose();
  }
}
