import Link from "next/link";
import { Brand } from "./art";
export default function Missing() {
  return (
    <main className="wrap reference">
      <Brand />
      <h1>404 · Missing piece</h1>
      <p>That page isn’t here. Choose a project to start again.</p>
      <Link className="button solid" href="/#ideas">
        Explore projects
      </Link>
    </main>
  );
}
