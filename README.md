# Mapa de Terremotos - Modulo 4

Projeto desenvolvido para a atividade **Personalizando Marcadores**, do curso de
Programacao Orientada a Objetos. A aplicacao usa Java, Processing e Unfolding
Maps para exibir cidades e terremotos em um mapa interativo.

![Demonstracao do projeto](docs/project-demo.png)

## Objetivo

O projeto organiza os marcadores do mapa em uma hierarquia de classes. A classe
abstrata `EarthquakeMarker` concentra o comportamento comum dos terremotos,
enquanto `LandQuakeMarker` e `OceanQuakeMarker` personalizam a forma visual de
cada tipo de ocorrencia. A classe `CityMarker` representa as cidades.

## Funcionalidades

- Exibe terremotos e cidades em um mapa mundial.
- Diferencia terremotos em terra e no oceano usando formas distintas.
- Varia o tamanho do marcador conforme a magnitude do terremoto.
- Usa cores para indicar a profundidade: raso, intermediario e profundo.
- Marca terremotos recentes com um X.
- Conta terremotos por pais e tambem no oceano pelo console.
- Mantem o mapa dentro de limites de zoom e arrasto para evitar cortes visuais.
- Inclui uma legenda em portugues com as categorias dos marcadores.

## Estrutura

- `src/module4/EarthquakeCityMap.java`: classe principal da aplicacao.
- `src/module4/EarthquakeMarker.java`: classe abstrata dos terremotos.
- `src/module4/LandQuakeMarker.java`: marcador de terremoto em terra.
- `src/module4/OceanQuakeMarker.java`: marcador de terremoto no oceano.
- `src/module4/CityMarker.java`: marcador de cidade.
- `src/parsing/ParseFeed.java`: leitura dos dados de terremotos.
- `data/`: arquivos de cidades, paises, terremotos e testes.
- `docs/uml-module4.md`: diagrama UML da hierarquia de classes.
- `docs/project-demo.png`: imagem de demonstracao do projeto.

## Como abrir no VS Code

1. Abra o VS Code.
2. Acesse **File > Open Folder...**.
3. Selecione `C:\Users\divan\Desktop\Projeto 4 coursera`.
4. Abra o terminal integrado em **Terminal > New Terminal**.

## Como executar

No terminal do VS Code, dentro da pasta do projeto:

```powershell
.\build.ps1
.\run.ps1
```

Se o PowerShell bloquear a execucao de scripts, rode:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

Depois execute novamente:

```powershell
.\run.ps1
```

## Testes

O projeto esta configurado com `OFFLINE = true`, entao usa o arquivo local
`data/earthquakes.atom` por padrao.

Para testar a contagem de terremotos, descomente uma linha por vez em
`src/module4/EarthquakeCityMap.java`:

```java
// earthquakeSource = "data/test1.atom";
// earthquakeSource = "data/test2.atom";
```

Compare a saida do console com:

- `data/test1.out.txt`
- `data/test2.out.txt`

As saidas nao precisam ter formatacao identica, mas os paises e as quantidades
devem corresponder.

## Observacoes

O mapa usa um provedor alternativo de tiles baseado no Carto Light, pois a URL
antiga do OpenStreetMap usada em algumas versoes do Unfolding Maps pode falhar.
Os dados principais ficam locais para facilitar a avaliacao offline.
