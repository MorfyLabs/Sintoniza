# Atualização pelo GitHub

Cada build do Actions publica um **Release** (`build-N`) com o `Sintoniza.apk`. No app, **Início > Atualizar o app** compara o número do build instalado com o do último Release, baixa o APK e abre o instalador do Android.

## Configuração (uma vez)

1. **Chave de assinatura fixa.** Sem ela cada build sai assinado de um jeito e o Android recusa instalar por cima. Crie uma chave e guarde nos segredos do repositório (*Settings > Secrets and variables > Actions*):
   - `SINTONIZA_KEYSTORE_B64`: o arquivo `.jks` em base64
   - `SINTONIZA_KEYSTORE_PASS`: a senha (alias da chave: `sintoniza`)

   ```powershell
   keytool -genkeypair -keystore sintoniza.jks -alias sintoniza -keyalg RSA -keysize 2048 -validity 12000
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("sintoniza.jks"))
   ```
   Guarde uma cópia do `.jks` em lugar seguro (nunca no repositório). Se perdê-lo, será preciso desinstalar e instalar de novo.
2. **Código de acesso (repositório privado).** Em *GitHub > Settings > Developer settings > Fine-grained tokens*, crie um token só para este repositório com permissão **Contents: Read-only** e cole no campo do app.

A primeira instalação com a chave fixa exige desinstalar a versão antiga (era assinada com outra chave). Depois disso as atualizações entram por cima.
