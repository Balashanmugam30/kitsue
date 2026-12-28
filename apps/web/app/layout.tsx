import "./style.css";
export const metadata = {
  title: "Kitsue — Your ideas. Made real.",
  description:
    "Discover student engineering projects, plan a build and reuse the parts you own.",
};
export default function Layout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
