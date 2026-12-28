import Link from "next/link";
import { Brand } from "../art";
export default function Privacy() {
  return (
    <main className="wrap reference">
      <Brand />
      <h1>Privacy</h1>
      <p>
        Your browser draft lasts until reload. A session flag remembers the
        introduction. The cost check sends the sample board and parts to your
        local API when requested.
      </p>
      <p>
        Android keeps work on this device. Lens needs permission for a live
        preview. No automatic camera uploads or recognition. Journal photographs
        use references to the files you choose.
      </p>
      <Link href="/" className="button solid">
        Return home
      </Link>
    </main>
  );
}
