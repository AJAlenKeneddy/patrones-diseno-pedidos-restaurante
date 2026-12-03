# Actualiza el indice del informe con Microsoft Word y exporta el PDF (sin escribir en consola: con la
# salida redirigida Word se quedaba esperando). Uso, desde la raiz del proyecto:
#   powershell -ExecutionPolicy Bypass -File docs\informe\exportar_pdf.ps1 -Docx <copia.docx> -Pdf <salida.pdf> -Log <log.txt>
# Trabaje sobre una copia fuera de OneDrive y copie luego el .docx y el .pdf a docs\informe.
param([string]$Docx, [string]$Pdf, [string]$Log)
"inicio" | Out-File $Log
$word = New-Object -ComObject Word.Application
"word creado v=$($word.Version)" | Out-File $Log -Append
$word.Visible = $false
$word.DisplayAlerts = 0
$word.Options.UpdateLinksAtOpen = $false
try {
    $doc = $word.Documents.Open($Docx, $false, $false, $false, "", "", $false, "", "", 0, 0, $false, $false, 0, $true)
    "abierto" | Out-File $Log -Append
    foreach ($toc in $doc.TablesOfContents) { $toc.Update() }
    "toc1" | Out-File $Log -Append
    foreach ($toc in $doc.TablesOfContents) { $toc.Update() }
    "toc2" | Out-File $Log -Append
    $doc.Save()
    "guardado" | Out-File $Log -Append
    $doc.ExportAsFixedFormat($Pdf, 17)
    "pdf; paginas=" + $doc.ComputeStatistics(2) | Out-File $Log -Append
    $doc.Close($false)
} catch {
    "ERROR: $_" | Out-File $Log -Append
} finally {
    $word.Quit()
}
"fin" | Out-File $Log -Append

