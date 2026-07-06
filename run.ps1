cd "$PSScriptRoot"
Write-Host "JugglerLike を実行中..."
java -cp "bin;lib/sqlite-jdbc-3.45.0.0.jar;lib/slf4j-api-2.0.9.jar" JugglerLike.JugglerLike
Read-Host "実行を終了するにはEnterキーを押してください"
