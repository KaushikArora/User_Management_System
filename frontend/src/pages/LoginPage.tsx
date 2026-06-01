import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { loginSchema, type LoginFormData } from '../lib/validations'
import { useAuth } from '../context/AuthContext'
import { Eye, EyeOff, ArrowRight, Loader2, Fingerprint, Users, ShieldCheck, Zap } from 'lucide-react'
import type { AxiosError } from '../lib/api'
import type { ApiError } from '../types'

export default function LoginPage() {
  const navigate = useNavigate()
  const { login } = useAuth()
  const [showPassword, setShowPassword] = useState(false)
  const [serverError, setServerError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const { register, handleSubmit, formState: { errors } } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
  })

  const onSubmit = async (data: LoginFormData) => {
    setServerError('')
    setIsSubmitting(true)
    try {
      const response = await login(data)
      navigate(response.role === 'ADMIN' ? '/admin/dashboard' : '/profile')
    } catch (err) {
      const axiosErr = err as AxiosError<ApiError>
      setServerError(axiosErr.response?.data?.message || 'Invalid credentials. Please try again.')
    } finally {
      setIsSubmitting(false)
    }
  }

  const features = [
    { icon: Users, title: 'User Management', desc: 'Seamless CRUD operations with role-based access' },
    { icon: ShieldCheck, title: 'Secure Auth', desc: 'JWT tokens with BCrypt password hashing' },
    { icon: Zap, title: 'Real-time', desc: 'Instant status updates and live dashboard' },
  ]

  return (
    <div className="min-h-screen flex bg-[#09090b] relative overflow-hidden">
      <div className="orb orb-1" />
      <div className="orb orb-2" />

      {/* Left — Branding */}
      <div className="hidden lg:flex lg:w-1/2 flex-col justify-between p-12 relative">
        <div className="animate-fade-up">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-10 h-10 rounded-xl bg-primary-500/15 border border-primary-500/30 flex items-center justify-center">
              <Fingerprint className="w-5 h-5 text-primary-400" />
            </div>
            <span className="text-lg font-bold text-surface-200 tracking-tight">Xebia</span>
          </div>
        </div>

        <div className="space-y-8 animate-fade-up delay-100">
          <div>
            <h1 className="text-5xl font-extrabold tracking-tight leading-[1.1] text-white mb-4">
              User Management<br />
              <span className="gradient-text">Made Simple.</span>
            </h1>
            <p className="text-surface-400 text-lg max-w-md leading-relaxed">
              A powerful admin dashboard to manage users, roles, and permissions — built for the Xebia Virtual Internship.
            </p>
          </div>

          <div className="space-y-4">
            {features.map((f) => (
              <div key={f.title} className="flex items-start gap-4 p-4 rounded-2xl bg-white/[0.03] border border-white/[0.06] hover:bg-white/[0.05] transition-colors">
                <div className="w-10 h-10 rounded-xl bg-primary-500/10 border border-primary-500/20 flex items-center justify-center shrink-0">
                  <f.icon className="w-5 h-5 text-primary-400" />
                </div>
                <div>
                  <p className="text-sm font-semibold text-surface-100 mb-0.5">{f.title}</p>
                  <p className="text-xs text-surface-500 leading-relaxed">{f.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <p className="text-xs text-surface-600 animate-fade-up delay-300">
          © 2025 Gs Dwiwedi · Xebia Virtual Internship
        </p>
      </div>

      {/* Right — Login Form */}
      <div className="w-full lg:w-1/2 flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-[420px] animate-fade-up delay-100">
          {/* Mobile logo */}
          <div className="flex items-center gap-3 mb-10 lg:hidden">
            <div className="w-9 h-9 rounded-xl bg-primary-500/15 border border-primary-500/30 flex items-center justify-center">
              <Fingerprint className="w-5 h-5 text-primary-400" />
            </div>
            <span className="text-lg font-bold text-surface-200 tracking-tight">Xebia UMS</span>
          </div>

          <div className="mb-8">
            <h2 className="text-2xl font-bold text-white tracking-tight mb-2">Welcome back</h2>
            <p className="text-surface-500 text-sm">Enter your credentials to access the dashboard</p>
          </div>

          {serverError && (
            <div className="mb-6 px-4 py-3 rounded-xl bg-danger/10 border border-danger/20 text-danger text-sm animate-scale-in" id="login-error">
              {serverError}
            </div>
          )}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" id="login-form">
            <div>
              <label htmlFor="login-email" className="block text-[13px] font-medium text-surface-400 mb-2">Email</label>
              <input id="login-email" type="email" autoComplete="email" {...register('email')}
                className="input-field" placeholder="admin@xebia.com" />
              {errors.email && <p className="mt-1.5 text-xs text-danger">{errors.email.message}</p>}
            </div>

            <div>
              <label htmlFor="login-password" className="block text-[13px] font-medium text-surface-400 mb-2">Password</label>
              <div className="relative">
                <input id="login-password" type={showPassword ? 'text' : 'password'} autoComplete="current-password"
                  {...register('password')} className="input-field pr-11" placeholder="••••••••" />
                <button type="button" onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-surface-600 hover:text-surface-300 transition-colors p-1" id="toggle-password">
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
              {errors.password && <p className="mt-1.5 text-xs text-danger">{errors.password.message}</p>}
            </div>

            <button type="submit" disabled={isSubmitting} className="btn-primary mt-2" id="login-submit">
              {isSubmitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <ArrowRight className="w-4 h-4" />}
              {isSubmitting ? 'Signing in...' : 'Sign in'}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-surface-500">
            No account?{' '}
            <Link to="/register" className="text-primary-400 hover:text-primary-300 font-medium transition-colors" id="register-link">
              Create one
            </Link>
          </p>

          <div className="mt-8 p-4 rounded-2xl bg-white/[0.03] border border-white/[0.06]">
            <p className="text-[11px] text-surface-600 uppercase tracking-widest font-semibold mb-2">Demo Credentials</p>
            <div className="flex items-center justify-between text-xs">
              <span className="text-surface-400 font-mono">admin@xebia.com</span>
              <span className="text-surface-600">·</span>
              <span className="text-surface-400 font-mono">Admin@123</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
