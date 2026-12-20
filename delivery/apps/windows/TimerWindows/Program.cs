using Microsoft.Web.WebView2.WinForms;
using System.Diagnostics;
using System.Net.Http;
using System.Text.Json;
using System.Text.RegularExpressions;

namespace TimerWindows;

internal static class Program { [STAThread] static void Main(){ ApplicationConfiguration.Initialize(); Application.Run(new MainForm()); } }
internal sealed class MainForm : Form {
 private const string HomeUrl="https://syllabusandtimetracker.vercel.app/";
 private const string UpdateOrigin="https://timer-app-update.vercel.app";
 private const string AppId="timer-windows";
 private readonly WebView2 browser=new(){Dock=DockStyle.Fill};
 private readonly HttpClient http=new(){Timeout=TimeSpan.FromSeconds(12)};
 private readonly ToolStripStatusLabel status=new("Ready");
 public MainForm(){Text="Syllabus Tracker";Width=1280;Height=820;MinimumSize=new Size(800,550);var menu=new MenuStrip();var about=new ToolStripMenuItem("About / Check for updates");about.Click+=async(_,_)=>await CheckUpdateAsync(true);menu.Items.Add(about);var strip=new StatusStrip();strip.Items.Add(status);Controls.Add(browser);Controls.Add(strip);Controls.Add(menu);MainMenuStrip=menu;Shown+=async(_,_)=>{await browser.EnsureCoreWebView2Async();browser.Source=new Uri(HomeUrl);_=CheckUpdateAsync(false);};var timer=new System.Windows.Forms.Timer{Interval=30*60*1000};timer.Tick+=async(_,_)=>await CheckUpdateAsync(false);timer.Start();}
 private async Task CheckUpdateAsync(bool showStatus){if(string.IsNullOrWhiteSpace(UpdateOrigin)){if(showStatus)MessageBox.Show("The independent update website URL has not been configured yet.","Updates");return;}try{status.Text="Checking updates…";var current=typeof(Program).Assembly.GetName().Version?.ToString(3)??"1.0.0";var uri=$"{UpdateOrigin.TrimEnd('/')}/api/manifest/{AppId}/windows?current={Uri.EscapeDataString(current)}";using var doc=JsonDocument.Parse(await http.GetStringAsync(uri));var root=doc.RootElement;if(root.GetProperty("appId").GetString()!=AppId||root.GetProperty("platform").GetString()!="windows"||!root.GetProperty("available").GetBoolean()){status.Text="Up to date";return;}var version=root.GetProperty("latestVersion").GetString()??"";if(!Version.TryParse(version.TrimStart('v','V'),out var latest)||!Version.TryParse(current,out var installed)||latest<=installed){status.Text="Up to date";return;}var download=root.GetProperty("downloadUrl").GetString()??"";if(!Uri.TryCreate(download,UriKind.Absolute,out var asset)||asset.Scheme!=Uri.UriSchemeHttps||!Regex.IsMatch(asset.AbsolutePath,@"\.(exe|msi|msix|zip)$",RegexOptions.IgnoreCase))throw new InvalidDataException("Invalid Windows update asset URL.");var notes=root.TryGetProperty("releaseNotes",out var n)?n.GetString():"";var mandatory=root.TryGetProperty("mandatory",out var m)&&m.GetBoolean();status.Text=$"Update available: {version}";if(showStatus||mandatory){var choice=MessageBox.Show($"Version {version} is available.\n\n{notes}\n\nOpen the secure download page?","Syllabus Tracker update",MessageBoxButtons.YesNo,MessageBoxIcon.Information);if(choice==DialogResult.Yes)Process.Start(new ProcessStartInfo(asset.ToString()){UseShellExecute=true});}}catch(Exception ex){status.Text="Update check unavailable";if(showStatus)MessageBox.Show(ex.Message,"Update check");}}
}
