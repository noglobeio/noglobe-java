# Links

A link lets somebody without an account open one file, or store one file, until the link ends. The bucket stays
private.

- [A link to a file](#a-link-to-a-file)
- [Another address for people](#another-address-for-people)
- [A link that takes a file](#a-link-that-takes-a-file)
- [Upload from a browser](#upload-from-a-browser)
- [End a link early](#end-a-link-early)
- [What to be careful with](#what-to-be-careful-with)

The examples continue this one. Their `import` lines belong at the top of your file.

```java
import io.noglobe.client.NoglobeClient;

NoglobeClient storage = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();
```

## A link to a file

```java
import java.time.Duration;

String key = "2026/12/customer-1842.pdf";

// The browser shows the PDF:
String show = storage.createLink("statements", key, Duration.ofDays(30));

// The browser saves it under this name:
String save = storage.createLink("statements", key, Duration.ofDays(30), "Statement December 2026.pdf");
```

- **How long:** from one second to 366 days. Anything else is an `IllegalArgumentException`. Parts of a second do not count.
- **How often:** as often as somebody likes until it ends.
- **The name** may have any characters, also `Çıxarış.pdf`. It can be read in the link.
- **The server is not asked.** The link is calculated in your program from the key, so you can make millions, and it works for a file that
  will be uploaded later. But nobody tells you if the file does not exist, or if the access key may not read it: then whoever opens the link
  sees a page that says that there is nothing, or that the link does not work.
- **The file may end before the link.** Whichever ends first counts.

A link is about 500 characters long. In a mail, put it into the `href` of an HTML mail, and escape the `&` in it; the
[example](Send-a-file-to-a-customer.md#the-mail) does that.

When the link does not work any more, a browser shows a short page: "This link does not work any more. It has ended, or a part of it is
missing. Ask whoever sent it for a new one."

## Another address for people

The link begins with the `endpoint`. Often a program reaches the server under an address inside the own network, which customers
cannot open. Give the address for people as `publicEndpoint`:

```java
import io.noglobe.client.NoglobeClient;
import java.time.Duration;

NoglobeClient inside = NoglobeClient.builder()
    .endpoint("http://10.0.0.5:9000")               // for this program
    .publicEndpoint("https://files.example.com")    // in links
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();

System.out.println(inside.createLink("statements", "a.pdf", Duration.ofDays(1)));
// https://files.example.com/statements/a.pdf?X-Amz-...
```

Both addresses must lead to the same noglobe. The address is a part of the signature, so replacing it in a finished link does not work,
and a proxy in front of noglobe must pass on the header `Host` as it came.

## A link that takes a file

`createUploadLink` is the opposite: whoever has it can store one file under this one key, without an account.

```java
import java.time.Duration;

String address = storage.createUploadLink("statements", "incoming/4711.jpg", Duration.ofMinutes(10));
```

The file is sent with one `PUT` request, here from another Java program that knows nothing about noglobe:

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

String upload = storage.createUploadLink("statements", "incoming/4712.pdf", Duration.ofMinutes(10));

HttpRequest put = HttpRequest.newBuilder(URI.create(upload))
    .header("Content-Type", "application/pdf")
    .PUT(HttpRequest.BodyPublishers.ofFile(Path.of("statement.pdf")))
    .build();
var answer = HttpClient.newHttpClient().send(put, HttpResponse.BodyHandlers.discarding());
System.out.println(answer.statusCode()); // 200
```

- From one second to 7 days. Minutes are usually enough.
- Until it ends it can be used again, and each time it replaces the file. Use a new key for each upload, made by your
  program and not by the user.
- The sender decides the type and the size, up to 5 GiB. Look at the file with `getInfo` before you use it.
- For files that nobody fetches, give the bucket a [rule](Administration.md#delete-old-files-by-a-rule) that deletes everything under
  `incoming/` after some days.

## Upload from a browser

With such a link, the file goes from the browser to noglobe directly, and your application does not carry its bytes.

**1. Allow it for your web site.** A browser sends a file to another address only if that server agrees. This is a rule of the bucket, called
CORS. Set it once, on the tab **Settings** of the bucket in the console, or from a program with a [key for administration](Administration.md):

```java
import io.noglobe.client.CorsRule;
import io.noglobe.client.NoglobeAdmin;
import io.noglobe.client.SetBucketCorsRequest;
import java.util.List;

NoglobeAdmin admin = NoglobeAdmin.builder()
    .endpoint("https://console.example.com")
    .accessKey(System.getenv("NOGLOBE_ADMIN_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_ADMIN_SECRET_KEY"))
    .build();

admin.setBucketCors("statements", new SetBucketCorsRequest(List.of(new CorsRule(
    "web-site",                          // a name for the rule
    List.of("https://www.example.com"),  // the address of your pages
    List.of("PUT"),                      // what they may do
    List.of("content-type"),             // headers that they may send
    List.of(),                           // headers of the answer that they may read
    3600L))));                           // seconds for which the browser remembers this
```

The rule gives nobody access. The link is still needed.

**2. Make the link** in your application with `createUploadLink`, for a user who is signed in, and give it to the page.

**3. Send the file** in the page:

```html
<input type="file" id="file">
<script>
  document.getElementById("file").onchange = async (event) => {
    const file = event.target.files[0];
    const address = await (await fetch("/upload-link", { method: "POST" })).text(); // from your application
    const answer = await fetch(address, { method: "PUT", body: file });
    alert(answer.ok ? "Thank you!" : "That did not work: " + answer.status);
  };
</script>
```

The browser sends the type of the file by itself. If `fetch` fails with *Failed to fetch* and there is no status, the rule from the first step is missing, or it has
another address than your page: `http` or `https` and the port count too.

## End a link early

Links are not kept in a list on the server, so a single one cannot be taken back. There are two ways to end them:

- **Delete the file.** All links to it stop working at once.
- **Disable the access key** that made them, in the console or with [`setAccessKeyStatus`](Administration.md#disable-or-replace-a-key). This ends
  all links made with this key, and the program that uses it stops working too. A key that expires ends its links as well.

If you have to be able to end one link and keep the file, let the server make the link. It remembers these links, and each can be ended
alone. This is a call of `NoglobeAdmin`, but the key of your application is enough for it: it needs `s3:GetObject`, as for `createLink`.

```java
import io.noglobe.client.CreateShareLinkRequest;
import io.noglobe.client.DeleteShareLinkRequest;
import io.noglobe.client.Link;
import io.noglobe.client.NoglobeAdmin;
import java.time.Duration;

NoglobeAdmin sharing = NoglobeAdmin.builder()
    .endpoint("https://console.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();

Link shared = sharing.createShareLink("statements",
    new CreateShareLinkRequest("2026/12/customer-1842.pdf", Duration.ofDays(30).toSeconds(), true)); // true: save it
System.out.println(shared.address());

sharing.deleteShareLink("statements", new DeleteShareLinkRequest(shared.id()));
```

`address()` begins with the `public_url` from the [configuration of the server](https://noglobe.io/docs/configuration.html). If that is not
set, it begins with `/`: put the address of the server before it. These links are for a few files that people share, not for a million mails.

## What to be careful with

- **Whoever has the link can open the file.** Send it only to the person it is for, and let it live as short as possible.
- **Do not write links into logs.** The same holds for tools that count clicks in mails: they see the links.
- **The bucket, the key, the name of the file and the id of the access key can be read in the link.** The secret key cannot.
- **For very sensitive files**, let people sign in to your application, and make a link for a few minutes there. The
  [controller](Send-a-file-to-a-customer.md#a-short-link-for-a-customer-who-is-signed-in) of the example does that.
