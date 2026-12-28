import "@fontsource-variable/manrope/index.css";
import "./style.css";
export const metadata = {
  title: "Kitsue — Your ideas. Made real.",
  description:
    "Discover engineering projects, plan your build and make use of the parts you own.",
};
export default function Layout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
