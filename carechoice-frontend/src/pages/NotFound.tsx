import { ArrowLeft, SearchX } from 'lucide-react';
import { Link } from 'react-router-dom';
import { MarketingLayout } from '../components/Layout';

export default function NotFound() {
  return <MarketingLayout><div className="mx-auto flex min-h-[65vh] max-w-lg flex-col items-center justify-center px-5 py-16 text-center"><div className="grid h-20 w-20 place-items-center rounded-3xl bg-[#e6f6ee] text-sea"><SearchX size={36}/></div><p className="eyebrow mt-7">404 · Page not found</p><h1 className="mt-3 text-4xl font-extrabold text-ink">We couldn't find that page.</h1><p className="muted mt-3">The link may be outdated or the page may have moved.</p><Link className="btn-primary mt-7" to="/"><ArrowLeft size={18}/> Return home</Link></div></MarketingLayout>;
}
