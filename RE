# Emu Detectors Lab

App Android que executa os dois detectores Java fornecidos pelo usuário.

## Arquivos originais integrados

- `EmuInputDevicesDetector.java`
- `EmuDetector.java`

O único ajuste feito nos dois arquivos é trocar:
`package org.telegram.messenger;`
por:
`package com.rootchecklab.emudetectors;`

Nenhum método, constante, condição, fluxo, valor ou algoritmo dos dois arquivos foi alterado.

`EmuInputDevicesDetector.java` referencia `FileLog.e(e)`, que pertence ao Telegram e não está presente neste projeto. Para manter o detector inalterado, foi adicionado `FileLog.java`, uma implementação mínima de compatibilidade que encaminha a exceção para `android.util.Log`.

`EmuDetector.java` usa `androidx.core.content.ContextCompat`; a dependência AndroidX Core foi adicionada ao Gradle.

## Execução

O app executa os dois métodos:
- `EmuDetector.with(applicationContext).detect()`
- `EmuInputDevicesDetector.detect()`

O primeiro detector já chama `EmuInputDevicesDetector.detect()` internamente como parte de seu fluxo original. O segundo resultado é mostrado separadamente porque você pediu para carregar e executar os dois arquivos. Portanto, o detector de dispositivos de entrada é avaliado duas vezes na rodada, sem alteração de seu código.

O detector original tem telephony desabilitado por padrão (`isTelephony = false`), e o app não altera essa configuração. O app declara permissões usadas pelo código original; não adiciona solicitações de permissões em runtime nem altera a lógica do detector.

## Build

Envie o projeto ao GitHub. O workflow `Build Emu Detectors Lab` gera `app-debug.apk` e publica como artefato em Actions.
