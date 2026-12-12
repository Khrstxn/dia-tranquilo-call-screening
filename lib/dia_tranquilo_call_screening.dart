
import 'package:flutter/services.dart';

class DiaTranquiloCallScreening {
  static const MethodChannel _channel =
      MethodChannel('com.diatranquilo.callscreening/methods');

  // DISPONIBILIDADE E AUTORIZACAO

  static Future<bool> estaDisponivel() async {
    return await _channel.invokeMethod<bool>(
          'estaDisponivel',
        ) ??
        false;
  }

  static Future<bool> possuiAutorizacao() async {
    return await _channel.invokeMethod<bool>(
          'possuiAutorizacao',
        ) ??
        false;
  }

  static Future<bool> solicitarAutorizacao() async {
    return await _channel.invokeMethod<bool>(
          'solicitarAutorizacao',
        ) ??
        false;
  }

  // BLOQUEIO DE DESCONHECIDOS

  static Future<bool> configurarBloqueioDesconhecidos({
    required bool ativo,
  }) async {
    return await _channel.invokeMethod<bool>(
          'configurarBloqueioDesconhecidos',
          {'ativo': ativo},
        ) ??
        false;
  }

  static Future<bool>
      obterConfiguracaoBloqueioDesconhecidos() async {
    return await _channel.invokeMethod<bool>(
          'obterConfiguracaoBloqueioDesconhecidos',
        ) ??
        false;
  }

  // PROTECAO CONTRA SPAM

  static Future<bool> configurarBloqueioSpam({
    required bool ativo,
  }) async {
    return await _channel.invokeMethod<bool>(
          'configurarBloqueioSpam',
          {'ativo': ativo},
        ) ??
        false;
  }

  static Future<bool> obterConfiguracaoBloqueioSpam() async {
    return await _channel.invokeMethod<bool>(
          'obterConfiguracaoBloqueioSpam',
        ) ??
        false;
  }

  // BLOQUEIO POR HORARIO

  static Future<bool> configurarBloqueioPorHorario({
    required bool ativo,
    required int inicioMinutos,
    required int terminoMinutos,
  }) async {
    if (inicioMinutos < 0 || inicioMinutos > 1439) {
      throw ArgumentError.value(
        inicioMinutos,
        'inicioMinutos',
        'Deve estar entre 0 e 1439.',
      );
    }

    if (terminoMinutos < 0 || terminoMinutos > 1439) {
      throw ArgumentError.value(
        terminoMinutos,
        'terminoMinutos',
        'Deve estar entre 0 e 1439.',
      );
    }

    return await _channel.invokeMethod<bool>(
          'configurarBloqueioPorHorario',
          {
            'ativo': ativo,
            'inicioMinutos': inicioMinutos,
            'terminoMinutos': terminoMinutos,
          },
        ) ??
        false;
  }

  static Future<Map<String, dynamic>>
      obterConfiguracaoBloqueioPorHorario() async {
    return await _channel.invokeMapMethod<String, dynamic>(
          'obterConfiguracaoBloqueioPorHorario',
        ) ??
        <String, dynamic>{};
  }

  // HISTORICO DE LIGACOES BLOQUEADAS

  static Future<List<Map<String, dynamic>>>
      obterUltimosBloqueios() async {
    final lista = await _channel.invokeListMethod<dynamic>(
      'obterUltimosBloqueios',
    );

    return (lista ?? <dynamic>[])
        .map((item) => Map<String, dynamic>.from(item as Map))
        .take(3)
        .toList();
  }

  // BLOQUEIO DE NUMEROS ESPECIFICOS

  static Future<List<String>> obterNumerosBloqueados() async {
    return await _channel.invokeListMethod<String>(
          'obterNumerosBloqueados',
        ) ??
        <String>[];
  }

  static Future<bool> adicionarNumeroBloqueado(
    String valor,
  ) async {
    return await _channel.invokeMethod<bool>(
          'adicionarNumeroBloqueado',
          {'valor': valor},
        ) ??
        false;
  }

  static Future<bool> removerNumeroBloqueado(
    String valor,
  ) async {
    return await _channel.invokeMethod<bool>(
          'removerNumeroBloqueado',
          {'valor': valor},
        ) ??
        false;
  }

  // BLOQUEIO POR PREFIXOS

  static Future<List<String>> obterPrefixosBloqueados() async {
    return await _channel.invokeListMethod<String>(
          'obterPrefixosBloqueados',
        ) ??
        <String>[];
  }

  static Future<bool> adicionarPrefixoBloqueado(
    String valor,
  ) async {
    return await _channel.invokeMethod<bool>(
          'adicionarPrefixoBloqueado',
          {'valor': valor},
        ) ??
        false;
  }

  static Future<bool> removerPrefixoBloqueado(
    String valor,
  ) async {
    return await _channel.invokeMethod<bool>(
          'removerPrefixoBloqueado',
          {'valor': valor},
        ) ??
        false;
  }
}
