# noglobe for Java

noglobe is a server that stores files: PDFs, pictures, backups, anything. You run it on your own
machines. Files are kept in **buckets**, which are like top folders, and each file has a **key**, which is
its name, such as `2026/12/customer-1842.pdf`.

This library is how a Java or Kotlin program uses that server. With it a program can

- store files and read them again,
- let the server delete a file by itself after some time,
- make a **link** that opens one file in a browser, without an account, until it ends,
- administer the server: buckets, users, access keys, policies.

## What it needs

- Java 17 or newer. The only dependency is Jackson.
- A noglobe server, version 0.5 or newer. The
  [quick start](https://noglobe.io/docs/quick-start.html) runs one on your own computer in two minutes.
- An **access key**: a name and a secret with which your program signs its requests. You make one in
  the web console of the server.

## The shortest useful program

It stores a text and prints a link that anybody can open for one hour.

```java
import io.noglobe.client.NoglobeClient;
import java.time.Duration;

public class Shortest {
  public static void main(String[] args) {
    NoglobeClient storage = NoglobeClient.builder()
        .endpoint("https://files.example.com")
        .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
        .build();

    storage.upload("statements", "hello.txt", "Hello!");
    System.out.println(storage.createLink("statements", "hello.txt", Duration.ofHours(1)));
  }
}
```

There is no login, and nothing to open or to close.

## The pages

| Page | What it answers |
|---|---|
| [Getting started](Getting-started.md) | Install it, make a bucket and a key, the first program step by step |
| [Send a file to a customer](Send-a-file-to-a-customer.md) | A whole Spring Boot application: PDF, upload, link, mail, tests |
| [Files](Files.md) | Every method for files with its options and errors |
| [Links](Links.md) | Links to download and to upload, also from a browser |
| [Administration](Administration.md) | Buckets, users, keys and policies from a program |
| [Errors and retries](Errors-and-retries.md) | What is thrown, what the codes mean, what is tried again |
| [Configuration](Configuration.md) | All options, certificates, proxies, threads, tests |
| [Upgrading from 0.4](Upgrading-from-0.4.md) | For programs that used the version with the login |

The code is written in the [noglobe repository](https://github.com/noglobeio/noglobe), folder
`clients/java`. Please open issues and pull requests there.
