param(
    [string]$TitleLike = "Kingdom Pinball",
    [string]$OutPath = "C:\Users\DELL\Downloads\NEW PINBALL\LesothoPinballSummitEdition\window-capture.png"
)

Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms

$code = @"
using System;
using System.Text;
using System.Runtime.InteropServices;

public static class Win32Capture {
    public delegate bool EnumWindowsProc(IntPtr hWnd, IntPtr lParam);

    [DllImport("user32.dll")]
    public static extern bool EnumWindows(EnumWindowsProc lpEnumFunc, IntPtr lParam);

    [DllImport("user32.dll", CharSet = CharSet.Unicode)]
    public static extern int GetWindowText(IntPtr hWnd, StringBuilder text, int count);

    [DllImport("user32.dll")]
    public static extern bool IsWindowVisible(IntPtr hWnd);

    [DllImport("user32.dll")]
    public static extern bool SetForegroundWindow(IntPtr hWnd);

    [DllImport("user32.dll")]
    public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);

    [DllImport("user32.dll")]
    public static extern bool GetWindowRect(IntPtr hWnd, out RECT rect);

    [StructLayout(LayoutKind.Sequential)]
    public struct RECT {
        public int Left;
        public int Top;
        public int Right;
        public int Bottom;
    }
}
"@

Add-Type -TypeDefinition $code

$match = $null
[Win32Capture]::EnumWindows({
    param($hWnd, $lParam)
    if (-not [Win32Capture]::IsWindowVisible($hWnd)) {
        return $true
    }
    $builder = New-Object System.Text.StringBuilder 512
    [void][Win32Capture]::GetWindowText($hWnd, $builder, $builder.Capacity)
    $title = $builder.ToString()
    if ($title -like "*$TitleLike*") {
        $script:match = [PSCustomObject]@{
            Handle = $hWnd
            Title = $title
        }
        return $false
    }
    return $true
}, [IntPtr]::Zero) | Out-Null

if (-not $match) {
    throw "Window containing '$TitleLike' was not found."
}

[Win32Capture]::ShowWindow($match.Handle, 9) | Out-Null
[Win32Capture]::SetForegroundWindow($match.Handle) | Out-Null
Start-Sleep -Milliseconds 600

$rect = New-Object Win32Capture+RECT
[Win32Capture]::GetWindowRect($match.Handle, [ref]$rect) | Out-Null

$width = $rect.Right - $rect.Left
$height = $rect.Bottom - $rect.Top
$bitmap = New-Object System.Drawing.Bitmap $width, $height
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bitmap.Size)
$bitmap.Save($OutPath, [System.Drawing.Imaging.ImageFormat]::Png)
$graphics.Dispose()
$bitmap.Dispose()

Write-Output $OutPath
