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
        local API when requested. The optional planner sends your demo
        preferences, equipment and idea to the same local service on submission.
      </p>
      <p>
        Android keeps work on this device. Lens needs permission for a live
        preview and optional on-device family suggestions. No camera frames are
        stored or uploaded by Kitsue. Optional marker tracking uses Google Play
        Services for AR. Journal photographs use references to files you choose.
        A previous notebook copy stays in private app storage. Clipboard exports
        leave the app.
      </p>
      <Link href="/" className="button solid">
        Return home
      </Link>
    </main>
  );
}
